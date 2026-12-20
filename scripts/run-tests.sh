#!/usr/bin/env bash
set -euo pipefail
group="${1:-unit}"
cd "$(dirname "$0")/.."
status=0
mvn -B clean test -Dgroups="$group" -DfailIfNoTests=true 2>&1 | tee build.log || status=$?
./scripts/summary.sh || true
exit "$status"
