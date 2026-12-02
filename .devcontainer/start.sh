#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
bash .devcontainer/prepare.sh
docker compose -f .devcontainer/.local/compose.yaml up -d --build dev
container_id="$(docker compose -f .devcontainer/.local/compose.yaml ps -q dev)"
[[ -n "$container_id" ]] || { echo 'Conteneur introuvable.' >&2; exit 1; }
docker exec --user root "$container_id" bash -c '
set -e
if [ "$(id -g vscode)" != "$2" ]; then groupmod -o -g "$2" vscode; fi
if [ "$(id -u vscode)" != "$1" ]; then usermod -o -u "$1" vscode; fi
chown -R vscode:vscode /home/vscode
' _ "$(id -u)" "$(id -g)"
printf '%s' "$container_id" > .devcontainer/.local/container-id
