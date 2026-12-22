#!/usr/bin/env bash
# Every second: the time, running sessions, slots and the queue. Stop it with kill.
url=${GRID_URL:-http://localhost:4444}
while true; do
  r=$(curl -s -m 2 -X POST -H 'Content-Type: application/json' \
    --data '{"query":"{ grid { sessionCount maxSession sessionQueueSize } }"}' "$url/graphql")
  echo "$(date +%T) $(echo "$r" | grep -oE '"(sessionCount|maxSession|sessionQueueSize)" *: *[0-9]+' | tr -d '" ' | tr '\n' ' ')"
  sleep 1
done
