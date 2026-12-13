#!/usr/bin/env bash
set -euo pipefail
mkdir -p phone-check
adb() { timeout 40s "$ANDROID_HOME/platform-tools/adb" "$@" </dev/null; }
app=com.mochy.mochymusic.bitchord.debug
collect() {
    if [[ -n "${logger:-}" ]]; then kill "$logger" || true; fi
    adb exec-out run-as "$app" cat files/last_crash.txt >phone-check/crash.txt || true
    adb logcat -d "*:W" | tail -2000 > phone-check/errors.txt || true
    adb exec-out screencap -p > phone-check/final.png || true
    for name in player lyrics immersive queue; do
        adb exec-out run-as "$app" cat "files/bc-$name.png" > "phone-check/$name.png" || true
    done
}
trap collect EXIT
adb shell wm size 720x1600
adb shell wm density 300
adb install -r "$(find app/build/outputs/apk/universalFoss/debug -name '*.apk' -print -quit)"
adb install -r "$(find app/build/outputs/apk/androidTest/universalFoss/debug -name '*.apk' -print -quit)"
adb shell pm grant "$app" android.permission.POST_NOTIFICATIONS
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0
"$ANDROID_HOME/platform-tools/adb" logcat -v threadtime TestRunner:I "*:W" >phone-check/live.txt </dev/null &
logger=$!
timeout 130s "$ANDROID_HOME/platform-tools/adb" shell am instrument -w -e class com.mochyy.mochymusic.ui.player.BitChordPhoneTest "$app.test/androidx.test.runner.AndroidJUnitRunner" | tee phone-check/result.txt
grep -F 'OK (1 test)' phone-check/result.txt
