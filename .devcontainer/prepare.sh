#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
fail() { printf '\n%s\n' "$*" >&2; exit 1; }
command -v docker >/dev/null || fail 'Docker introuvable. Sous Windows, activer l integration Docker Desktop pour cette distribution WSL.'
docker info >/dev/null 2>&1 || fail 'Demarrer Docker Desktop (Windows) ou le service Docker (Mint), puis reessayer.'
docker compose version >/dev/null 2>&1 || fail 'Le plugin Docker Compose est requis.'
[[ -n "${DISPLAY:-}" ]] || fail 'Affichage absent. Ouvrir VS Code depuis WSL sous Windows ou depuis la session graphique Mint.'
umask 077
mkdir -p .local
if [[ -d /mnt/wslg/.X11-unix ]]; then
    x11=/mnt/wslg/.X11-unix
    pulse=/mnt/wslg/PulseServer
    [[ -S "$pulse" ]] || fail 'WSLg : serveur audio absent. Verifier que WSLg fonctionne.'
    : > .local/Xauthority
    : > .local/pulse-cookie
else
    bash mint/prepare-host.sh
    x11=/tmp/.X11-unix
    pulse="$XDG_RUNTIME_DIR/pulse/native"
fi
# Les scalaires YAML sont quotes ; refuser les retours ligne dans les valeurs.
quote() {
    [[ "$1" != *$'\n'* && "$1" != *$'\r'* ]] || fail 'Valeur de configuration invalide.'
    local value="${1//\'/\'\'}"
    printf "'%s'" "$value"
}
cat > .local/compose.yaml <<EOF
name: rabbit-hell-survivor
services:
  dev:
    build:
      context: ..
      dockerfile: Dockerfile
    init: true
    command: ["sleep", "infinity"]
    environment:
      DISPLAY: $(quote "$DISPLAY")
      XAUTHORITY: /run/host-auth/Xauthority
      PULSE_SERVER: unix:/run/host-pulse/native
      PULSE_COOKIE: /run/host-auth/pulse-cookie
      LIBGL_ALWAYS_SOFTWARE: '1'
      GALLIUM_DRIVER: llvmpipe
      ALSOFT_DRIVERS: pulse
    volumes:
      - type: bind
        source: ../..
        target: /workspace
      - type: bind
        source: .
        target: /run/host-auth
        read_only: true
      - type: bind
        source: $(quote "$x11")
        target: /tmp/.X11-unix
        read_only: true
      - type: bind
        source: $(quote "$pulse")
        target: /run/host-pulse/native
        read_only: true
EOF
docker compose -f .local/compose.yaml config --quiet
printf '\nEnvironnement configure automatiquement.\n'
