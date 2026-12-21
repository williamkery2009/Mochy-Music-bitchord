set -eu
mkdir -p "proof/$1"
app=app.williamkery.resonance.$1
adb shell wm size 720x1600
adb shell wm density 320
apk=${2:-Resonance-Prism-universal.apk}
if [[ "$apk" == Resonance-universal.apk ]]; then apk=Resonance-Prism-universal.apk; fi
adb install "$apk"
adb logcat -c
adb shell monkey -p "$app" -c android.intent.category.LAUNCHER 1
sleep 14
adb exec-out screencap -p >proof/$1/onboarding.png
adb shell dumpsys gfxinfo "$app" >proof/$1/frames.txt
adb logcat -b crash -d >proof/$1/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/$1/crash.txt
adb shell settings put secure show_ime_with_hard_keyboard 1
adb shell input tap 320 1160
sleep 3
adb exec-out screencap -p >proof/$1/keyboard.png
adb shell input text Listener
sleep 2
adb exec-out screencap -p >proof/$1/typed.png
adb shell input keyevent 66
sleep 4
adb exec-out screencap -p >proof/$1/step2.png
adb shell input tap 355 1456
sleep 9
adb exec-out screencap -p >proof/$1/after.png
adb shell settings put secure show_ime_with_hard_keyboard 0
adb logcat -b crash -d >proof/$1/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/$1/crash.txt
python3 - <<'PY'
import math,array,wave
with wave.open('/tmp/Resonance.wav','wb') as f:
 f.setparams((2,2,48000,0,'NONE','NONE'))
 for second in range(60):
  notes=[110,330,440,660,880,1320,1980,3520][second%8:]
  pcm=array.array('h')
  for i in range(48000):
   y=int(sum(1000*math.sin(2*math.pi*n*i/48000) for n in notes))
   pcm.extend([y,y])
  f.writeframes(pcm.tobytes())
PY
adb shell pm grant "$app" android.permission.READ_MEDIA_AUDIO
adb shell pm grant "$app" android.permission.POST_NOTIFICATIONS
adb push /tmp/Resonance.wav /sdcard/Music/Resonance.wav
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Music/Resonance.wav
sleep 4
adb shell am start -a android.intent.action.VIEW -d file:///sdcard/Music/Resonance.wav -t audio/wav -p "$app"
sleep 7
adb shell am start -n "$app/com.music.bitchord.MainActivity" --ez bitchord.openPlayer true
sleep 12
adb exec-out screencap -p >proof/$1/player.png
adb shell dumpsys gfxinfo "$app" reset >/dev/null
sleep 18
adb exec-out screencap -p >proof/$1/playing.png
adb shell dumpsys media_session >proof/$1/session.txt
adb shell dumpsys gfxinfo "$app" >proof/$1/player-frames.txt
adb logcat -b crash -d >proof/$1/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/$1/crash.txt

adb push /tmp/Surround.m4a /sdcard/Music/Surround.m4a
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Music/Surround.m4a
sleep 3
adb shell am start -a android.intent.action.VIEW -d file:///sdcard/Music/Surround.m4a -t audio/mp4 -p "$app"
sleep 6
adb shell am start -n "$app/com.music.bitchord.MainActivity" --ez bitchord.openPlayer true
sleep 8
adb exec-out screencap -p >proof/$1/surround.png
adb shell dumpsys media_session >proof/$1/surround-session.txt
sleep 6
adb exec-out screencap -p >proof/$1/surround2.png
adb logcat -d | grep -iE 'decoder=|eac3|e-ac-3|ffmpeg|PlaybackException' | tail -100 >proof/$1/decoder.txt
adb logcat -b crash -d >proof/$1/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/$1/crash.txt
grep -q 'state=PLAYING' proof/$1/surround-session.txt
adb logcat -d -s System.out:I >proof/$1/renderer.txt
grep -F "ResonanceHRTF channels=6 rate=48000" proof/$1/renderer.txt
adb shell mkdir -p "/sdcard/Android/media/$app"
adb logcat -c
adb push /tmp/Core.ec3 /sdcard/Android/media/$app/Core.ec3
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Android/media/$app/Core.ec3
sleep 3
adb shell am start -a android.intent.action.VIEW -d file:///sdcard/Android/media/$app/Core.ec3 -t audio/eac3 -p "$app"
sleep 6
adb shell am start -n "$app/com.music.bitchord.MainActivity" --ez bitchord.openPlayer true
sleep 8
adb exec-out screencap -p >proof/$1/core.png
adb shell dumpsys media_session >proof/$1/core-session.txt
adb logcat -d | grep -iE 'ResonanceCodec|eac3|e-ac-3|ffmpeg|PlaybackException' | tail -100 >proof/$1/decoder.txt
adb logcat -b crash -d >proof/$1/crash.txt
adb shell pidof "$app"
! grep -F "$app" proof/$1/crash.txt
adb logcat -d -s System.out:I >proof/$1/core-renderer.txt
grep -q "state=PLAYING" proof/$1/core-session.txt
grep -F "ResonanceHRTF channels=6 rate=48000" proof/$1/core-renderer.txt
adb shell dumpsys gfxinfo "$app" framestats >proof/$1/timing.txt
# Synthetic, publicly redistributable object metadata and E-AC-3 packets.
curl --retry 3 -fsSL https://raw.githubusercontent.com/chyinan/OpenJOC/b7f807fc77f077056a71da1979e5166de289874c/crates/openjoc-capi/tests/fixtures/joc.lifecycle.ec3 -o /tmp/joc.ec3
echo "b860509a1613134931e1e39b9d2b6d4d31687b1a6586d8e2bcf5fe99e7da14f8  /tmp/joc.ec3" | sha256sum -c -
for n in {1..8}; do cat /tmp/joc.ec3; done >/tmp/Objects.ec3
adb push /tmp/Objects.ec3 /sdcard/Android/media/$app/Objects.ec3
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Android/media/$app/Objects.ec3
sleep 3
adb logcat -c
adb shell am start -a android.intent.action.VIEW -d file:///sdcard/Android/media/$app/Objects.ec3 -t audio/eac3 -p "$app"
sleep 10
adb shell dumpsys media_session >proof/$1/joc-session.txt
adb logcat -d >proof/$1/joc.txt
grep -F "ResonanceJOC 7.1.4 binaural PCM" proof/$1/joc.txt
grep -q "state=PLAYING" proof/$1/joc-session.txt
adb shell pidof "$app"
adb shell am start -a android.settings.APPLICATION_DETAILS_SETTINGS -d package:"$app"
sleep 4
adb exec-out screencap -p >proof/$1/icon.png
adb shell am force-stop "$app"

# One-time README captures, isolated from the playback assertions above.
# Only screenshots and session state go in the proof directory.
set +e
(
  set -eu
  out="proof/$1"
  tmp=$(mktemp -d)
  trap 'adb shell am force-stop "$app"; adb shell rm -f /sdcard/Music/Preview.m4a; rm -rf "$tmp"' EXIT
  capture() {
    adb exec-out screencap -p >"$out/$1.png"
    adb shell dumpsys media_session | grep -E 'state=PlaybackState|metadata: size=' >"$out/$1.txt" || :
  }
  adb shell am start -n "$app/com.music.bitchord.MainActivity"
  sleep 9
  adb shell input keyevent KEYCODE_MEDIA_PAUSE
  adb shell am start -a android.intent.action.VIEW -d 'https://music.youtube.com/watch?v=fHI8X4OXluQ' -p "$app"
  sleep 19
  adb shell am start -n "$app/com.music.bitchord.MainActivity" --ez bitchord.openPlayer true
  sleep 6
  capture track
  sleep 8
  capture track2
  adb shell input tap 575 1350
  sleep 3
  capture queue
  adb shell input tap 140 1350
  sleep 5
  capture words
  adb shell am force-stop "$app"

  # Official 30-second preview, Apple Music track 1499378607 (After Hours).
  curl --retry 2 -fsSL --max-time 30 'https://audio-ssl.itunes.apple.com/itunes-assets/AudioPreview211/v4/19/d6/60/19d660ff-e3a9-8377-15a3-ce4b28e89cac/mzaf_18422426156481158187.plus.aac.p.m4a' -o "$tmp/clip.m4a"
  curl --retry 2 -fsSL --max-time 30 'https://is1-ssl.mzstatic.com/image/thumb/Music125/v4/6f/bc/e6/6fbce6c4-c38c-72d8-4fd0-66cfff32f679/20UMGIM12176.rgb.jpg/800x800bb.jpg' -o "$tmp/cover.jpg"
  ffmpeg -loglevel error -i "$tmp/clip.m4a" -i "$tmp/cover.jpg" -map 0:a -map 1:v -c copy -disposition:v:0 attached_pic -metadata title='Blinding Lights' -metadata artist='The Weeknd' -metadata album='After Hours' "$tmp/Preview.m4a"
  adb push "$tmp/Preview.m4a" /sdcard/Music/Preview.m4a
  adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Music/Preview.m4a
  sleep 4
  adb shell am start -n "$app/com.music.bitchord.MainActivity"
  sleep 8
  adb shell am start -a android.intent.action.VIEW -d file:///sdcard/Music/Preview.m4a -t audio/mp4 -p "$app"
  sleep 4
  adb shell am start -n "$app/com.music.bitchord.MainActivity" --ez bitchord.openPlayer true
  sleep 4
  capture preview
  sleep 4
  capture preview2
  adb shell input tap 575 1350
  sleep 2
  capture previewqueue
  adb shell input tap 140 1350
  sleep 3
  capture previewlyrics
  adb shell input tap 140 1350
  sleep 2
  adb shell input swipe 360 120 360 1420 450
  sleep 2
  capture previewhome
)
if [ "$?" -ne 0 ]; then echo "::warning::Optional screenshot capture unavailable"; fi
set -e
