#!/usr/bin/env bash
# Waits until the Grid has at least $1 slots (default 1), for at most 120 seconds.
set -euo pipefail
want=${1:-1}; url=${GRID_URL:-http://localhost:4444}
for i in $(seq 1 120); do
  slots=$(curl -s -m 2 -X POST -H 'Content-Type: application/json' \
    --data '{"query":"{ grid { maxSession } }"}' "$url/graphql" | grep -o '"maxSession" *: *[0-9]*' | grep -o '[0-9]*$' || true)
  if [ "${slots:-0}" -ge "$want" ]; then echo "Grid ready with $slots slots after $i s"; exit 0; fi
  sleep 1
done
echo "The Grid didn't get $want slots in 120 s"; exit 1
