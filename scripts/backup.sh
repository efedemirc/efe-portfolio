#!/usr/bin/env bash
# Writes the database of the production setup into a compressed file and prints its name.
# Usage: ./scripts/backup.sh      Another folder: BACKUP_DIR=/some/folder ./scripts/backup.sh
set -euo pipefail
cd "$(dirname "$0")/.."
umask 077 # only the owner may read backups

folder="${BACKUP_DIR:-backups}"
file="$folder/portfolio-$(date -u +%Y%m%dT%H%M%SZ)${1:+-$1}.sql.gz"
mkdir -p "$folder"

# Under a temporary name first, so that a failed backup never looks like a good one
trap 'rm -f "$file.part"' EXIT
docker compose -f compose.prod.yml exec -T db sh -c 'pg_dump -U "$POSTGRES_USER" "$POSTGRES_DB"' | gzip >"$file.part"
mv "$file.part" "$file"
echo "$file"
