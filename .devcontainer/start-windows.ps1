$repoRoot = Split-Path -Parent $PSScriptRoot
$ErrorActionPreference = 'Stop'
try {
    Set-Location -LiteralPath $repoRoot
    $code = Get-Command code.cmd -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source -First 1
    if (-not $code) {
        $code = @("$env:LOCALAPPDATA\Programs\Microsoft VS Code\bin\code.cmd", "$env:ProgramFiles\Microsoft VS Code\bin\code.cmd") | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    }
    if (-not $code) { throw 'Installer VS Code pour Windows, puis relancer DEMARRER.exe.' }
    # VS Code transmet l'agent Windows ; aucune cle privee n'est montee.
    $sshAdd = "$env:WINDIR\System32\OpenSSH\ssh-add.exe"
    if (Test-Path -LiteralPath $sshAdd) {
        $savedPreference = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        & $sshAdd -l *> $null
        $agentStatus = $LASTEXITCODE
        $ErrorActionPreference = $savedPreference
        if ($agentStatus -eq 1) {
            Write-Warning 'Agent SSH vide. Dans PowerShell Windows, charger votre cle existante avec ssh-add, puis rouvrir VS Code.'
        } elseif ($agentStatus -ne 0) {
            Write-Warning 'Agent SSH Windows inaccessible. Dans PowerShell administrateur : Set-Service ssh-agent -StartupType Automatic ; Start-Service ssh-agent. Puis PowerShell normal : ssh-add. Details dans README.md.'
        }
    } else {
        Write-Warning 'Client OpenSSH Windows absent. Voir la section Git / SSH du README.'
    }
    Write-Host 'Verification des extensions VS Code...'
    foreach ($extension in @('ms-vscode-remote.remote-containers', 'ms-vscode-remote.remote-wsl')) {
        & $code --install-extension $extension
        if ($LASTEXITCODE -ne 0) { throw "Installation impossible : $extension. Verifier Internet." }
    }
    $docker = Get-Command docker.exe -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source -First 1
    if (-not $docker) { throw 'Installer Docker Desktop puis relancer.' }
    # PowerShell 5 transforme parfois stderr natif en erreur : masquer seulement la sonde.
    $ErrorActionPreference = 'Continue'
    & $docker info --format '{{.OSType}}' 2>$null
    $ready = $LASTEXITCODE -eq 0
    $ErrorActionPreference = 'Stop'
    if (-not $ready) {
        $desktop = @("$env:LOCALAPPDATA\Programs\DockerDesktop\Docker Desktop.exe", "$env:ProgramFiles\Docker\Docker\Docker Desktop.exe") | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
        if (-not $desktop) { throw 'Ouvrir Docker Desktop puis relancer.' }
        Start-Process -FilePath $desktop -WindowStyle Hidden
        Write-Host 'Demarrage de Docker Desktop...'
        $deadline = (Get-Date).AddSeconds(120)
        do {
            Start-Sleep -Seconds 3
            $ErrorActionPreference = 'Continue'
            & $docker info --format '{{.OSType}}' 2>$null
            $ready = $LASTEXITCODE -eq 0
            $ErrorActionPreference = 'Stop'
            if ($ready) { break }
        } while ((Get-Date) -lt $deadline)
        if (-not $ready) { throw 'Docker ne repond pas. Terminer son demarrage puis relancer.' }
    }
    $raw = & wsl.exe --list --quiet
    if ($LASTEXITCODE -ne 0) { throw 'Impossible de lire les distributions WSL.' }
    $distributions = @($raw | ForEach-Object { ("$_" -replace "`0", '').Trim() } | Where-Object { $_ -and $_ -notmatch '^docker-desktop' })
    $selected = $null
    foreach ($distribution in $distributions) {
        & wsl.exe --distribution $distribution --exec /bin/sh -c 'command -v bash >/dev/null 2>&1'
        if ($LASTEXITCODE -eq 0) { $selected = $distribution; break }
    }
    if (-not $selected) { throw 'Installer Ubuntu : wsl --install -d Ubuntu ; creer le compte, puis activer Ubuntu dans Docker Desktop > Settings > Resources > WSL Integration.' }
    Write-Host "Preparation et demarrage du conteneur via $selected..."
    & wsl.exe --distribution $selected --cd $repoRoot bash .devcontainer/start.sh
    if ($LASTEXITCODE -ne 0) { throw 'Preparation interrompue : consulter le message au-dessus. Verifier Docker Desktop > Settings > Resources > WSL Integration.' }
    $containerId = (Get-Content -Raw -LiteralPath '.devcontainer/.local/container-id').Trim()
    if ($containerId -notmatch '^[a-f0-9]{12,64}$') { throw 'Identifiant de conteneur invalide.' }
    $config = @{ containerId = $containerId } | ConvertTo-Json -Compress
    $hex = -join ([Text.Encoding]::UTF8.GetBytes($config) | ForEach-Object { $_.ToString('x2') })
    Write-Host 'Ouverture de VS Code directement dans le conteneur...'
    & $code --new-window --folder-uri "vscode-remote://attached-container+$hex/workspace"
    if ($LASTEXITCODE -ne 0) { throw 'Le conteneur tourne, mais VS Code ne peut pas etre ouvert.' }
    exit 0
} catch {
    Write-Host "`n$($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
