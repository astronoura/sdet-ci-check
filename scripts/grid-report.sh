#!/usr/bin/env bash
# What one run did: $1 is Maven's output, $2 the grid-watch file (optional).
set -uo pipefail
grep -E "Tests run:.*Fail" "$1" | tail -1
grep -E "Total time" "$1" | tail -1
grep -o 'started in [0-9]* ms' "$1" | awk '{s+=$3; if($3>m)m=$3; n++} END{if(n) print n" browsers started, average "int(s/n)" ms, slowest "m" ms"}'
if [ -n "${2:-}" ] && [ -f "$2" ]; then
  echo "most sessions at once: $(grep -o 'sessionCount:[0-9]*' "$2" | cut -d: -f2 | sort -n | tail -1)"
  echo "longest queue: $(grep -o 'sessionQueueSize:[0-9]*' "$2" | cut -d: -f2 | sort -n | tail -1)"
fi
