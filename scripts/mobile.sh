#!/usr/bin/env bash
# The emulator is up. Start Appium, wait for it, run the tests given as Maven arguments.
set -uo pipefail
mkdir -p target/mobile
adb devices; adb shell getprop ro.build.version.release; adb shell wm size
appium --log-no-colors --log target/mobile/appium.log ${APPIUM_ARGS:-} > /dev/null 2>&1 &
for i in $(seq 1 40); do curl -sf http://127.0.0.1:4723/status > /dev/null && break; sleep 0.5; done
curl -s http://127.0.0.1:4723/status; echo " after $i tries"
mvn -B -ntp test "$@"
code=$?
kill %1
exit $code
