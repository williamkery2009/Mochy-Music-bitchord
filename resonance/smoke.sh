set -eu
mkdir -p proof
app=app.williamkery.resonance
adb shell wm size 720x1600
adb shell wm density 320
adb install Resonance-universal.apk
adb logcat -c
adb shell monkey -p "$app" -c android.intent.category.LAUNCHER 1
sleep 14
adb exec-out screencap -p >proof/onboarding.png
adb shell dumpsys gfxinfo "$app" >proof/frames.txt
adb logcat -b crash -d >proof/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/crash.txt
