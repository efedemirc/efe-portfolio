#!/usr/bin/env bash
# Updates the server and the site: system packages, the code from main and the Docker images.
# Meant to run once a month from cron as root, see docs/deployment.md. Usage: ./scripts/update.sh
set -euo pipefail
cd "$(dirname "$0")/.."
export PATH="$PATH:/usr/local/sbin:/usr/sbin:/sbin" # cron leaves these out, apt needs them

compose() { docker compose -f compose.prod.yml "$@"; }
step() { echo "== $(date -u +%FT%TZ) $1"; }

# In a function, so that bash has read everything before git replaces this file
main() {
  trap 'code=$?; [ $code -eq 0 ] || step "FAILED, see the messages above"' EXIT

  step "backup"
  ./scripts/backup.sh before-update

  step "system packages"
  export DEBIAN_FRONTEND=noninteractive
  apt-get update -q
  # Settings changed by hand are kept
  apt-get upgrade -y -q -o Dpkg::Options::=--force-confdef -o Dpkg::Options::=--force-confold

  step "code"
  git pull --ff-only

  # The site keeps running during the build. If the build fails, the old version stays online.
  step "images"
  compose pull -q --ignore-buildable
  compose build -q --pull

  step "restart"
  compose up -d --force-recreate --wait --wait-timeout 240

  step "remove old images"
  docker image prune -f

  if [ -f /var/run/reboot-required ]; then
    step "done, the server restarts for the system updates and the site starts by itself"
    reboot
  else
    step "done"
  fi
}

main "$@"
exit
