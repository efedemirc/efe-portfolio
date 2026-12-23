#!/usr/bin/env bash
# Replaces the content of the production database with a backup. The current state is backed up first.
# Usage: ./scripts/restore.sh backups/portfolio-20270101T030000Z.sql.gz
set -euo pipefail
[ $# -eq 1 ] || { echo "Usage: $0 <backup file>" >&2; exit 1; }
file=$(realpath "$1")
cd "$(dirname "$0")/.."

compose() { docker compose -f compose.prod.yml "$@"; }

# A complete dump ends with this line. Read everything, so that gzip also checks the file.
if ! gzip -dc "$file" | grep "PostgreSQL database dump complete" >/dev/null; then
  echo "This backup is damaged or incomplete, nothing was changed: $file" >&2
  exit 1
fi

compose up -d --wait db
saved=$(./scripts/backup.sh before-restore) # stops here if this fails
echo "Current state saved to $saved"

trap 'compose up -d --wait' EXIT # start the site again, also after an error
compose stop backend
# One transaction: either everything is replaced or nothing. COMMIT is only sent after the whole file,
# so an interruption changes nothing (psql --single-transaction would commit the part it got).
# Dropping the schema also removes tables that are newer than the backup, Flyway creates them again
# when the backend starts.
{
  echo 'BEGIN;'
  echo 'DROP SCHEMA public CASCADE;'
  echo 'CREATE SCHEMA public AUTHORIZATION pg_database_owner;'
  echo 'GRANT USAGE ON SCHEMA public TO PUBLIC;'
  gzip -dc "$file" && echo 'COMMIT;'
} | compose exec -T db sh -c 'psql -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"' >/dev/null
echo "Restored $file"
