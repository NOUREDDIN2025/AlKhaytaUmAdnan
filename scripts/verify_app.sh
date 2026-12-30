#!/usr/bin/env bash
set -e
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -n com.umadnan.alkhayta/.MainActivity
sleep 12
PID=$(adb shell pidof com.umadnan.alkhayta || true)
echo "App PID: $PID"
adb shell screencap -p /sdcard/home.png
adb pull /sdcard/home.png ./home-screenshot.png
if [ -z "$PID" ]; then
  echo "APP FAILED TO START!"
  adb logcat -d | grep -i -E "FATAL|AndroidRuntime|Exception" | tail -n 50
  exit 1
fi
if adb logcat -d | grep -q -i "FATAL EXCEPTION"; then
  echo "CRASH DETECTED!"
  adb logcat -d | grep -A 25 -i "FATAL EXCEPTION"
  exit 1
fi
echo "APP RUNNING 100% WITHOUT CRASH!"