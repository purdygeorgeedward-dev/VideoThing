#!/bin/bash
# VideoThing: install the x86_64 APK in the CI emulator, open it, play a video,
# take screenshots into report/ and fail on a crash.
set -u
PKG=org.videolan.vlc.debug
MAIN=$PKG/org.videolan.vlc.StartActivity
mkdir -p report
shot() { adb exec-out screencap -p > "report/$1.png"; }

APK=$(find application/app/build/outputs/apk -name '*x86_64.apk' | head -1)
adb install -r -g "$APK" | tee report/install.txt
grep -q Success report/install.txt || exit 1
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow

ffmpeg -loglevel error -y -f lavfi -i testsrc2=size=1280x720:rate=30 -f lavfi -i sine=frequency=440 \
    -t 90 -pix_fmt yuv420p -c:v libx264 -c:a aac /tmp/test.mp4
adb shell mkdir -p /sdcard/Movies
adb push /tmp/test.mp4 /sdcard/Movies/test.mp4

adb logcat -c
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 20
shot 01-first-start

adb shell am start -W -n $MAIN -a android.intent.action.VIEW -d file:///sdcard/Movies/test.mp4 -t video/mp4
sleep 10
shot 02-player

status=0
adb logcat -d > /tmp/logcat.txt
adb shell pidof $PKG > /dev/null || { echo "app is not running" | tee -a report/crash.txt; status=1; }
if grep -A30 -E "FATAL EXCEPTION|ANR in $PKG" /tmp/logcat.txt > /tmp/crash.txt; then
    head -200 /tmp/crash.txt >> report/crash.txt
    status=1
fi
exit $status
