set -eu
mkdir -p proof
app=app.williamkery.resonance.preview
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
adb shell input tap 320 1160
sleep 3
adb shell input text Listener
sleep 2
adb shell input keyevent 66
sleep 4
adb exec-out screencap -p >proof/step2.png
adb shell input tap 355 1456
sleep 9
adb exec-out screencap -p >proof/after.png
adb logcat -b crash -d >proof/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/crash.txt
