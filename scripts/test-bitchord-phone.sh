#!/usr/bin/env bash
set -euo pipefail
mkdir -p phone-check
adb() { timeout 40s "$ANDROID_HOME/platform-tools/adb" "$@" </dev/null; }
app=com.mochy.mochymusic.bitchord.debug
collect() {
    if [[ -n "${observer:-}" ]]; then kill "$observer" || true; fi
    if [[ -n "${logger:-}" ]]; then kill "$logger" || true; fi
    adb exec-out run-as "$app" cat files/bc-frames.txt > phone-check/frames.txt || true
    adb exec-out run-as "$app" cat files/last_crash.txt >phone-check/crash.txt || true
    adb logcat -d "*:W" | tail -2000 > phone-check/errors.txt || true
    adb exec-out screencap -p > phone-check/final.png || true
    for name in player paused lyrics immersive queue; do
        adb exec-out run-as "$app" cat "files/bc-$name.png" > "phone-check/$name.png" || true
    done
}
trap collect EXIT
adb shell wm size 720x1600
adb shell wm density 300
adb install -r "$(find app/build/outputs/apk/universalFoss/debug -name '*.apk' -print -quit)"
adb install -r "$(find app/build/outputs/apk/androidTest/universalFoss/debug -name '*.apk' -print -quit)"
# Only seed onboarding flags for a clean, disposable CI emulator.
[[ "${GITHUB_ACTIONS:-}" == true && "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
adb shell run-as "$app" mkdir -p no_backup files/datastore
adb shell run-as "$app" touch no_backup/setup_wizard_completed
python3 - <<'SEED' | "$ANDROID_HOME/platform-tools/adb" shell -T run-as "$app" tee files/datastore/settings.preferences_pb >/dev/null
import sys
for key in [b'setupCompleted', b'modulePackPrompted']:
    sys.stdout.buffer.write(bytes([10,len(key)+6,10,len(key)]) + key + bytes([18,2,8,1]))
SEED
adb shell pm grant "$app" android.permission.POST_NOTIFICATIONS
adb shell settings put global window_animation_scale 1
adb shell settings put global transition_animation_scale 1
adb shell settings put global animator_duration_scale 1
"$ANDROID_HOME/platform-tools/adb" logcat -v threadtime TestRunner:I "*:W" >phone-check/live.txt </dev/null &
logger=$!
(
    sleep 40
    adb exec-out screencap -p > phone-check/during.png
    adb shell dumpsys activity activities | grep -E 'Resumed|mochymusic' > phone-check/activity.txt || true
    adb shell ps -T | grep "$(adb shell pidof "$app" | tr -d '\r')" > phone-check/threads.txt || true
) &
observer=$!
timeout 95s "$ANDROID_HOME/platform-tools/adb" shell am instrument -w -e class com.mochyy.mochymusic.ui.player.BitChordPhoneTest "$app.test/androidx.test.runner.AndroidJUnitRunner" | tee phone-check/result.txt
grep -F 'OK (1 test)' phone-check/result.txt
