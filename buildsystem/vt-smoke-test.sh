#!/bin/bash
# VideoThing: install the x86_64 APK in the CI emulator and try it out.
# Screenshots and notes go into report/. Fails on a crash.
set -u
PKG=org.videolan.vlc.debug
MAIN=$PKG/org.videolan.vlc.StartActivity
PREFS=$PKG/org.videolan.vlc.gui.preferences.PreferencesActivity
mkdir -p report
note() { echo "$*" | tee -a report/steps.txt; }
shot() { adb exec-out screencap -p > "report/$1.png"; note "shot $1"; }
dump() { rm -f /tmp/ui.xml; for _ in 1 2 3; do adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 && adb pull /sdcard/ui.xml /tmp/ui.xml > /dev/null 2>&1 && return 0; sleep 2; done; return 1; }
# tap the first element whose text or resource-id matches
tap() {
    dump || { note "no ui dump while looking for $1"; return 1; }
    local xy
    xy=$(python3 -I buildsystem/vt-find.py /tmp/ui.xml "$1") || { note "not found: $1"; return 1; }
    adb shell input tap $xy
    note "tapped $1"
    sleep 2
}
has() { dump && python3 -I buildsystem/vt-find.py /tmp/ui.xml "$1" > /dev/null; }

APK=$(find application/app/build/outputs/apk -name '*x86_64.apk' | head -1)
adb install -r -g "$APK" | tee report/install.txt
grep -q Success report/install.txt || exit 1
adb root > /dev/null; adb wait-for-device; sleep 3
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow
adb shell pm grant $PKG android.permission.POST_NOTIFICATIONS
adb shell settings put secure immersive_mode_confirmations confirmed

ffmpeg -loglevel error -y -f lavfi -i testsrc2=size=1280x720:rate=30 -f lavfi -i sine=frequency=440 \
    -t 300 -pix_fmt yuv420p -c:v libx264 -c:a aac /tmp/test.mp4
adb shell mkdir -p /sdcard/Movies
adb push /tmp/test.mp4 /sdcard/Movies/test.mp4

adb logcat -c
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 > /dev/null
sleep 20
shot 01-first-start

play() {
    adb shell am start -W -n $MAIN -a android.intent.action.VIEW -d file:///sdcard/Movies/test.mp4 -t video/mp4 > /dev/null
    sleep 8
}
play
has "Got it" && tap "Got it"
# the first run shows gesture tips over the video
for _ in 1 2 3 4 5 6; do has "id:close" && tap "id:close" || break; done
shot 02-player

# two fingers: spread them apart and slide
adb shell 'sh -s' < buildsystem/vt-pinch.sh > report/pinch.txt 2>&1
sleep 1
shot 03-after-two-fingers
has "Reset picture" && note "PASS two-finger zoom showed Reset picture" || note "CHECK two-finger zoom: no Reset picture button seen"

open_options() {
    # the on-screen controls hide after a few seconds; then the up key opens the player options
    sleep 6
    adb shell input keyevent DPAD_UP; sleep 2
    has "Sleep timer" && return 0
    adb shell input tap 540 700; sleep 1
    tap "id:player_overlay_adv_function"
}
option() {
    open_options || { shot "no-options-$$"; return 1; }
    tap "$1" && return 0
    adb shell input swipe 540 1800 540 700 300; sleep 1
    tap "$1" && return 0
    shot "missing-option"
    return 1
}

has "Reset picture" && tap "Reset picture"
if option "Color correction"; then
    shot 04-color-panel
    dump && python3 -I buildsystem/vt-find.py /tmp/ui.xml "desc:Color strength" > /tmp/xy && { read -r x y < /tmp/xy; adb shell input tap 150 "$y"; sleep 6; }
    shot 05-color-changed
    adb shell input swipe 540 2200 540 1500 300; sleep 1
    tap "Reset"; tap "Close"
fi
if option "Screen setup"; then
    shot 06-screen-panel
    adb shell input swipe 540 2200 540 1400 400; sleep 1
    tap "Turn"; sleep 4; shot 07-turned
    tap "Reset"; tap "Close"
fi
if option "Sound sync"; then shot 08-sound-sync; tap "Close"; fi
if option "Test pattern"; then shot 09-test-pattern; adb shell input keyevent BACK; sleep 1; fi

# leave the player: the tube shut-off
adb shell input keyevent BACK; sleep 0.2; shot 10-shut-off; sleep 3; shot 11-back-in-app

adb shell am start -W -n $PREFS > /dev/null; sleep 4; shot 12-easy-settings
if tap "Accent color"; then tap "Pink"; sleep 3; shot 13-accent-live; fi

status=0
adb logcat -d > /tmp/logcat.txt
if grep -A40 -E "FATAL EXCEPTION|ANR in $PKG|Fatal signal" /tmp/logcat.txt > /tmp/crash.txt; then
    head -300 /tmp/crash.txt > report/crash.txt
    status=1
    note "FAIL crash seen, see crash.txt"
fi
grep -E "VideoThing|AndroidRuntime" /tmp/logcat.txt | tail -100 > report/log.txt
adb shell pidof $PKG > /dev/null || { note "FAIL app is not running at the end"; status=1; }

# start again with the pink accent, to check the swatches take
adb shell am force-stop $PKG
adb shell am start -W -n $PREFS > /dev/null; sleep 5; shot 14-pink
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1 > /dev/null; sleep 8; shot 15-pink-main
exit $status
