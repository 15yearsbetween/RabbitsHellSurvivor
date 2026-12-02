#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$(readlink -f "$0")")"
on_error() {
    local status=$?
    printf '\nDemarrage interrompu. Consulter le message ci-dessus.\n' >&2
    if [[ -t 0 ]]; then read -r -p 'Appuyer sur Entree pour fermer.' || true; fi
    exit "$status"
}
trap on_error ERR
if ! command -v code >/dev/null; then
    echo 'Installer VS Code et rendre la commande code disponible.' >&2
    false
fi
if ! command -v docker >/dev/null; then
    echo 'Installer Docker Engine et le plugin Docker Compose.' >&2
    false
fi
if ! docker info >/dev/null 2>&1; then
    echo 'Docker doit etre actif et accessible sans sudo pour votre compte.' >&2
    echo 'Apres installation/configuration de Docker, relancer ce fichier.' >&2
    false
fi
# Lancer VS Code depuis la session qui expose l'agent SSH du PC.
if ! command -v ssh-add >/dev/null || ! ssh-add -l >/dev/null 2>&1; then
    printf '\nGit SSH : agent absent ou sans cle. Charger votre cle avec ssh-add sur le PC. Si aucun agent ne fonctionne, suivre Linux Mint dans README.md puis relancer depuis le meme terminal.\n' >&2
fi
code --install-extension ms-vscode-remote.remote-containers
bash .devcontainer/start.sh
container_id="$(cat .devcontainer/.local/container-id)"
[[ "$container_id" =~ ^[a-f0-9]{12,64}$ ]]
config="$(printf '{"containerId":"%s"}' "$container_id")"
hex="$(printf '%s' "$config" | od -An -tx1 | tr -d ' \n')"
code --new-window --folder-uri "vscode-remote://attached-container+$hex/workspace"