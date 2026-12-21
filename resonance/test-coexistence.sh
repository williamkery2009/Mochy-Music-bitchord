#!/usr/bin/env bash
set -euo pipefail
a=app.williamkery.resonance.prism
b=com.music.bitchord
proof=coexistence-proof
mkdir -p "$proof"
capture() {
  adb logcat -b crash -d >"$proof/crashes.txt" || :
  adb logcat -d -s ActivityManager ActivityTaskManager AndroidRuntime MediaFocusControl >"$proof/system.txt" || :
  for pkg in "$a" "$b"; do
    adb shell dumpsys activity exit-info "$pkg" >"$proof/$pkg-exits.txt" || :
  done
}
trap capture EXIT
adb shell wm size 720x1600
adb shell wm density 320
# This runs only on the disposable AOSP emulator.
adb root
adb wait-for-device
adb install Resonance-Prism-universal.apk
adb install BitChord.apk
adb logcat -c
adb shell settings put secure show_ime_with_hard_keyboard 1
adb push /tmp/Switching.wav /sdcard/Music/Switching.wav
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Music/Switching.wav
for pkg in "$a" "$b"; do
  adb shell pm grant "$pkg" android.permission.READ_MEDIA_AUDIO
  adb shell pm grant "$pkg" android.permission.POST_NOTIFICATIONS
  adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1
  sleep 12
  adb shell input tap 320 1160
  sleep 2
  adb shell input text Listener
  adb shell input keyevent 66
  sleep 4
  adb shell input tap 355 1456
  sleep 7
  adb exec-out screencap -p >"$proof/$pkg-ready.png"
done
adb shell settings put secure show_ime_with_hard_keyboard 0
pid() { adb shell pidof -s "$1" | tr -d '\r'; }
play() {
  local pkg=$1 test=$2
  adb shell am start -W -a android.intent.action.VIEW -d file:///sdcard/Music/Switching.wav -t audio/wav -p "$pkg"
  for _ in {1..10}; do
    sleep 2
    adb shell dumpsys media_session >"$proof/$test-sessions.txt"
    if awk -v pkg="$pkg" '
      /package=/ { relevant=index($0,"package=" pkg)>0 }
      relevant && /state=PLAYING/ { found=1 }
      END { exit !found }
    ' "$proof/$test-sessions.txt"; then
      adb exec-out screencap -p >"$proof/$test.png"
      return
    fi
  done
  echo "Playback not confirmed for $pkg"; return 1
}
play "$a" resonance-first
pa=$(pid "$a" || true)
pb=$(pid "$b" || true)
echo "After launching both apps: Resonance pid=$pa; BitChord pid=$pb"
test -n "$pa" && test -n "$pb"
# Release builds strip Log.i. Match the wildcard listener to its process
# using the kernel socket inode, independent of log retention.
port_of() {
  local process=$1
  [[ "$process" =~ ^[0-9]+$ ]] || return 1
  adb shell "ls -l /proc/$process/fd" >"$proof/$process-fds.txt"
  adb shell cat /proc/net/tcp /proc/net/tcp6 >"$proof/$process-tcp.txt"
  python3 - "$proof/$process" <<'ENDPY'
import re, sys
from pathlib import Path
prefix = sys.argv[1]
sockets = set(re.findall(r"socket:\[(\d+)\]", Path(prefix + "-fds.txt").read_text()))
ports = set()
for line in Path(prefix + "-tcp.txt").read_text().splitlines():
    row = line.split()
    if len(row) >= 10 and row[3] == "0A" and row[9] in sockets:
        host, port = row[1].split(":")
        if int(host, 16) == 0:
            ports.add(int(port, 16))
if len(ports) != 1:
    sys.exit(f"Expected one wildcard TCP listener for {prefix}, found {ports}")
print(ports.pop())
ENDPY
}
porta=$(port_of "$pa")
portb=$(port_of "$pb")
echo "Connect ports: Resonance=$porta; BitChord=$portb"
test -n "$porta" && test -n "$portb" && test "$porta" != "$portb"
test "$portb" = 47231
play "$b" bitChord-takeover
test "$(pid "$a")" = "$pa"
play "$a" resonance-takeover
test "$(pid "$b")" = "$pb"
play "$b" bitChord-repeat
test "$(pid "$a")" = "$pa"
test "$(pid "$b")" = "$pb"
# Repeat while the official app starts first.
adb shell am force-stop "$a"
play "$b" bitChord-first
pb=$(pid "$b")
play "$a" resonance-second
pa=$(pid "$a")
test "$(pid "$b")" = "$pb"
porta=$(port_of "$pa")
portb=$(port_of "$pb")
test "$portb" = 47231
test "$porta" != "$portb"
adb logcat -b crash -d >"$proof/crashes.txt"
! grep -E 'Process: (app\.williamkery\.resonance\.prism|com\.music\.bitchord)[, :]' "$proof/crashes.txt"
echo "Both packages played and kept their original processes."
