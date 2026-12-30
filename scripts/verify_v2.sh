#!/usr/bin/env bash
set -e

adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -c
adb shell am start -n com.umadnan.alkhayta/.MainActivity
sleep 10

mkdir -p test_shots

# 1. الشاشة الرئيسية
adb shell screencap -p /sdcard/01_home.png
adb pull /sdcard/01_home.png test_shots/01_home.png

# 2. الانتقال إلى تبويب «الباترونة» (أسفل الشاشة - التبويب الثاني من اليمين في RTL)
adb shell input tap 675 2160
sleep 3
adb shell screencap -p /sdcard/02_draft.png
adb pull /sdcard/02_draft.png test_shots/02_draft.png

# 3. التمرير لأسفل لعرض لوحة الرسم القياسي وزر الأمام/الخلف وأزرار PDF
adb shell input swipe 540 1750 540 420 500
sleep 2
adb shell input swipe 540 1750 540 600 500
sleep 2
adb shell screencap -p /sdcard/03_canvas.png
adb pull /sdcard/03_canvas.png test_shots/03_canvas.png

PID=$(adb shell pidof com.umadnan.alkhayta || true)
echo "App PID: $PID"
if [ -z "$PID" ]; then
  echo "APP FAILED TO STAY ALIVE!"
  adb logcat -d | grep -i -E "FATAL|AndroidRuntime|Exception" | tail -n 50
  exit 1
fi
if adb logcat -d | grep -q -i "FATAL EXCEPTION"; then
  echo "CRASH DETECTED!"
  adb logcat -d | grep -A 25 -i "FATAL EXCEPTION"
  exit 1
fi
echo "ALL V2.0 CLOUD CHECKS PASSED!"