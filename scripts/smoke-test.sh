#!/usr/bin/env bash
# Starts the production setup with a throwaway database, checks it from the outside and removes it again.
# Needs Docker and free ports 80 and 443. Nothing outside of the project "portfolio-smoke" is touched.
set -euo pipefail
cd "$(dirname "$0")/.."

export COMPOSE_PROJECT_NAME=portfolio-smoke
export COMPOSE_DISABLE_ENV_FILE=1 # never use the real .env
export SITE_DOMAIN=portfolio.localhost DB_USER=smoke
export DB_PASSWORD='s:m@o/k e#1%&"$x' # special characters must work
work=$(mktemp -d)
export BACKUP_DIR="$work"

compose() { docker compose -f compose.prod.yml "$@"; }
ok() { echo "ok    $1"; }
fail() { echo "FAIL  $1" >&2; exit 1; }
site() { curl -sk --max-time 10 --resolve "$SITE_DOMAIN:443:127.0.0.1" --resolve "$SITE_DOMAIN:80:127.0.0.1" -A smoke-visitor "$@"; }
status() { site -o /dev/null -w '%{http_code}' "$1"; }
sql() { compose exec -T db sh -c 'psql -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB" -Atq' <<<"$1"; }

cleanup() {
  code=$?
  if [ $code -ne 0 ]; then compose logs --tail 30 || true; fi
  compose down -v --remove-orphans >/dev/null 2>&1 || true
  rm -rf "$work"
  exit $code
}

for name in SITE_DOMAIN DB_USER DB_PASSWORD; do
  if message=$(env "$name=" docker compose -f compose.prod.yml config 2>&1); then fail "starts without $name"; fi
  grep -q "$name" <<<"$message" || fail "the error does not name $name: $message"
done
ok "refuses to start without its settings"

trap cleanup EXIT
compose up -d --build --wait --wait-timeout 240 >"$work/up.log" 2>&1 || { tail -30 "$work/up.log"; fail "does not start"; }
ok "starts and all services are healthy"

[ "$(site -o /dev/null -w '%{http_code} %{redirect_url}' "http://$SITE_DOMAIN/")" = "308 https://$SITE_DOMAIN/" ] || fail "no redirect to HTTPS"
home=$(site "https://$SITE_DOMAIN/")
grep -q "https://$SITE_DOMAIN/preview.png" <<<"$home" || fail "link preview without the address of the site"
site "https://$SITE_DOMAIN/api/projects" | grep -q '"year"' || fail "API does not answer"
[ "$(site "https://$SITE_DOMAIN/api/cv.pdf" | head -c 4)" = "%PDF" ] || fail "CV is not a PDF"
ok "serves page, API and CV over HTTPS"

headers=$(site -o /dev/null -D - "https://$SITE_DOMAIN/" | tr -d '\r' | tr '[:upper:]' '[:lower:]')
for header in strict-transport-security content-security-policy x-content-type-options referrer-policy; do
  grep -q "^$header:" <<<"$headers" || fail "header $header is missing"
done
! grep -qE '^(server|via):' <<<"$headers" || fail "tells which server software it uses"
ok "sends the security headers"

for path in / /api/cv.pdf; do
  headers=$(site -o /dev/null -D - "https://$SITE_DOMAIN$path")
  grep -qi '^x-robots-tag: noindex' <<<"$headers" || fail "search engines may list $path"
done
ok "tells search engines not to list the site or the CV"

actuator=$(site "https://$SITE_DOMAIN/actuator/health")
grep -q '<div id="root">' <<<"$actuator" || fail "/actuator does not end at the page: $actuator"
ports=$(for id in $(compose ps -q); do docker port "$id"; done | sed 's/.*://' | sort -un | tr '\n' ' ')
[ "$ports" = "80 443 " ] || fail "open ports: $ports"
compose exec -T frontend nc -z -w 2 backend 8080 || fail "nginx does not reach the backend, so the next check proves nothing"
! compose exec -T frontend nc -z -w 2 db 5432 2>/dev/null || fail "the database is reachable from nginx"
ok "only ports 80 and 443 are open, the database is closed"

count=$(sql 'SELECT count(*) FROM project')
backup=$(./scripts/backup.sh | tail -1)
sql "DELETE FROM project; CREATE TABLE added_later (id int)"
[ "$(site "https://$SITE_DOMAIN/api/projects")" = "[]" ] || fail "the test change did not work"
# Each of these restores must fail and leave the database as it is
refuses() {
  ! "${@:2}" >/dev/null 2>&1 || fail "$1: reports success"
  [ "$(sql "SELECT to_regclass('added_later')")" = added_later ] || fail "$1: changes the database"
}
head -c 1500 "$backup" >"$work/cut.sql.gz"
refuses "restore of a cut file" ./scripts/restore.sh "$work/cut.sql.gz"
printf 'SELECT wrong;\n-- PostgreSQL database dump complete\n' | gzip >"$work/wrong.sql.gz"
refuses "restore with an SQL error" ./scripts/restore.sh "$work/wrong.sql.gz"
# A gzip that stops in the middle when the file is read the second time, after the check
mkdir "$work/bin"
cat >"$work/bin/gzip" <<STOP
#!/usr/bin/env bash
if [ "\${1:-}" = -dc ] && ! mkdir "$work/first-read" 2>/dev/null; then $(command -v gzip) "\$@" | head -n 60; exit 1; fi
exec $(command -v gzip) "\$@"
STOP
chmod +x "$work/bin/gzip"
refuses "interrupted restore" env PATH="$work/bin:$PATH" ./scripts/restore.sh "$backup"
touch "$work/not-a-folder"
refuses "restore without a safety backup" env BACKUP_DIR="$work/not-a-folder" ./scripts/restore.sh "$backup"
./scripts/restore.sh "$backup" >"$work/restore.log" 2>&1 || { cat "$work/restore.log"; fail "restore failed"; }
[ "$(sql 'SELECT count(*) FROM project')" = "$count" ] || fail "restore lost projects"
[ -z "$(sql "SELECT to_regclass('added_later')")" ] || fail "restore kept a newer table"
[ "$(status "https://$SITE_DOMAIN/api/projects")" = 200 ] || fail "API is down after the restore"
ok "backup and restore bring the content back"

compose stop frontend >/dev/null 2>&1
[ "$(status "https://$SITE_DOMAIN/")" = 502 ] || fail "expected an error page"
# Requests from this machine reach Caddy with the address of the Docker gateway
visitor=$(docker network inspect "${COMPOSE_PROJECT_NAME}_web" -f '{{(index .IPAM.Config 0).Gateway}}')
logs=$(compose logs --no-color 2>&1)
grep -q 'server running' <<<"$logs" || fail "no logs, so the next check proves nothing"
! grep -E "smoke-visitor|remote_ip|client_ip|${visitor//./\\.}([^0-9]|$)" <<<"$logs" || fail "logs contain visitor data"
ok "writes no visitor data into the logs"

sql "UPDATE project SET title = 'Still here'"
compose down >/dev/null 2>&1
compose up -d --wait --wait-timeout 240 >/dev/null 2>&1 || fail "does not start again"
site "https://$SITE_DOMAIN/api/projects" | grep -q 'Still here' || fail "data is gone after a restart"
./scripts/restore.sh "$(ls "$work"/portfolio-*.sql.gz | head -1)" >/dev/null 2>&1 || fail "second restore failed"
ok "keeps the data over a restart"

echo "All checks passed."
