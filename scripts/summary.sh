#!/usr/bin/env bash
# The counts and the failed tests, from Surefire's XML reports.
# In GitHub Actions it writes to the job summary; on my PC, to the screen.
set -euo pipefail
if [ -n "${GITHUB_STEP_SUMMARY:-}" ]; then exec >> "$GITHUB_STEP_SUMMARY"; fi
shopt -s nullglob
files=(target/surefire-reports/TEST-*.xml)
if [ ${#files[@]} -eq 0 ]; then
  echo "### No test results: the tests didn't run, or didn't finish."
  exit 0
fi
count() { grep -m1 -o '<testsuite [^>]*>' "$1" | grep -o " $2=\"[0-9]*\"" | grep -o '[0-9]*' || echo 0; }
total=0; failed=0; skipped=0
for f in "${files[@]}"; do
  total=$((total + $(count "$f" tests)))
  failed=$((failed + $(count "$f" failures) + $(count "$f" errors)))
  skipped=$((skipped + $(count "$f" skipped)))
done
if [ "$total" -eq 0 ]; then
  echo "### No tests ran. Check the group names."
  exit 0
fi
{
  echo "### $((total - failed - skipped)) passed, $failed failed, $skipped skipped"
  if [ "$failed" -gt 0 ]; then
    echo
    echo "| Failed | Class |"
    echo "| --- | --- |"
    awk '/<testcase /{ n=$0; sub(/.* name="/, "", n); sub(/".*/, "", n);
                       c=$0; sub(/.* classname="/, "", c); sub(/".*/, "", c) }
         /<(failure|error)[ >]/{ print "| " n " | " c " |" }' "${files[@]}" | sort -u
  fi
}
