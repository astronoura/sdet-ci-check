#!/usr/bin/env bash
# The phone is up. Start Appium, wait until it answers, run the tests, keep Maven's exit code.
set -uo pipefail
mkdir -p target/mobile
adb shell getprop ro.build.version.release | sed 's/^/Android /'
appium --address 127.0.0.1 --allow-insecure=uiautomator2:chromedriver_autodownload \
  --log-no-colors --log target/mobile/appium.log > /dev/null 2>&1 &
appium_pid=$!
for try in $(seq 1 60); do
  curl -sf http://127.0.0.1:4723/status > /dev/null && break
  sleep 0.5
done
curl -sf http://127.0.0.1:4723/status > /dev/null || { echo "Appium didn't start"; cat target/mobile/appium.log; exit 1; }
mvn -B -ntp test "$@"
status=$?
kill "$appium_pid"
exit $status
