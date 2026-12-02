#!/bin/sh
# Garante que o volume persistente seja gravavel e inicia o backend sem privilegios de root.
set -e

DB_DIR="$(dirname "${IFOCUS_DB_PATH:-/data/ifocus}")"
BACKUP_DIR="${IFOCUS_BACKUP_DIR:-/data/backups}"
mkdir -p "$DB_DIR" "$BACKUP_DIR"

if [ "$(id -u)" = "0" ]; then
  # Volumes montados (ex.: Fly.io) chegam como root; entrega a pasta ao usuario do app.
  chown -R 10001:10001 "$DB_DIR" "$BACKUP_DIR"
  if command -v setpriv >/dev/null 2>&1; then
    exec setpriv --reuid=10001 --regid=10001 --clear-groups java -jar /app/app.jar "$@"
  fi
fi

exec java -jar /app/app.jar "$@"
