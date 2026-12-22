#!/usr/bin/env bash
# Starts my own copy of the shop and waits until its API and its page answer.
set -euo pipefail
cd "$(dirname "$0")/.."
compose="docker compose -f docker/shop/docker-compose.yml"

wait_for() { # wait_for <what> <tries> <command...>
  local what="$1" tries="$2" i
  shift 2
  for i in $(seq 1 "$tries"); do
    if "$@" > /dev/null 2>&1; then
      echo "$(date +%T) $what is ready (try $i)"
      return 0
    fi
    sleep 1
  done
  echo "$what isn't ready after $tries tries" >&2
  $compose ps -a >&2
  $compose logs --tail 40 >&2
  return 1
}

grid_ready() { curl -s http://localhost:4444/status | grep -q '"ready": *true'; }

$compose up -d --quiet-pull
wait_for "The database" 60 $compose exec -T mariadb mysqladmin ping -h 127.0.0.1 -u user -proot --silent
$compose exec -T laravel-api php artisan migrate:fresh --seed --force > /dev/null
wait_for "The API" 30 curl -sf http://localhost:8091/status
wait_for "The page" 180 curl -sf http://localhost:4200
if [[ "${COMPOSE_PROFILES:-}" == *grid* ]]; then
  wait_for "The Grid" 60 grid_ready
fi

# A read-only user for the tests' checks. Its password comes from the environment: a new one every run.
: "${SHOP_DB_PASSWORD:?Set SHOP_DB_PASSWORD first}"
$compose exec -T mariadb mysql -h 127.0.0.1 -uroot -proot -e \
  "CREATE USER IF NOT EXISTS 'checker'@'%' IDENTIFIED BY '$SHOP_DB_PASSWORD'; GRANT SELECT ON toolshop.* TO 'checker'@'%';"
echo "$(date +%T) The read-only user is ready"
