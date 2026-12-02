#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
fail() { printf '%s\n' "$*" >&2; exit 1; }
command -v xauth >/dev/null || fail 'Installer xauth sur Mint : sudo apt install xauth'
[[ -n "${DISPLAY:-}" && -d /tmp/.X11-unix ]] || fail 'Ouvrir VS Code depuis une session graphique X11/XWayland.'
[[ -n "${XDG_RUNTIME_DIR:-}" && -S "$XDG_RUNTIME_DIR/pulse/native" ]] || fail 'Le serveur audio PulseAudio / pipewire-pulse est indisponible.'
umask 077
mkdir -p .local
chmod 700 .local
touch .local/Xauthority
chmod 600 .local/Xauthority
records="$(xauth nlist "$DISPLAY")"
[[ -n "$records" ]] || fail 'Aucun cookie X11 pour DISPLAY. Vérifier XAUTHORITY dans le terminal puis relancer code .'
# FamilyWild permet au cookie de fonctionner avec le nom du conteneur.
printf '%s\n' "$records" | sed 's/^..../ffff/' | xauth -f .local/Xauthority nmerge -
cookie="${PULSE_COOKIE:-${XDG_CONFIG_HOME:-$HOME/.config}/pulse/cookie}"
if [[ -f "$cookie" ]]; then
    cp "$cookie" .local/pulse-cookie
elif [[ -f "$HOME/.pulse-cookie" ]]; then
    cp "$HOME/.pulse-cookie" .local/pulse-cookie
else
    # PipeWire peut authentifier par UID sans cookie.
    : > .local/pulse-cookie
fi
chmod 600 .local/pulse-cookie
