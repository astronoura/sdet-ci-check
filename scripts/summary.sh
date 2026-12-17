#!/usr/bin/env bash
# What the last Maven run left in target/. No -e: grep finding nothing is not an error here.
set -uo pipefail
cd "$(dirname "$0")/.."
xml=(target/surefire-reports/TEST-*.xml)
[ -e "${xml[0]}" ] || { echo "No Surefire reports in target/"; exit 0; }
echo "Tests: $(grep -ho '<testcase ' "${xml[@]}" | wc -l)"
echo "Failed:"
grep -E '^\[ERROR\]   ' build.log 2>/dev/null | sed 's/^\[ERROR\]   /  /' | sort -u
echo "Slowest 5:"
grep -ho '<testcase name="[^"]*" classname="[^"]*" time="[^"]*"' "${xml[@]}" \
  | sed -E 's/.*name="([^"]*)" classname="([^"]*)" time="([^"]*)"/  \3 s  \2.\1/' | sort -k1,1 -rn | head -5
if ls target/allure-results/*-result.json > /dev/null 2>&1; then
  echo "Allure:"
  jq -r .status target/allure-results/*-result.json | sort | uniq -c
fi
