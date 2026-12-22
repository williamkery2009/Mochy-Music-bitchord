# Testing & Quality Control

## Test Matrix

| Layer | Command / Script | What It Verifies | Environment Needed |
| --- | --- | --- | --- |
| KEMAR spatial DSP | `g++ -std=c++17 -O3 resonance/spatial/test.cpp -o /tmp/test-spatial && /tmp/test-spatial` | 44.1/48 kHz × 2/6/8 ch binaural rendering | Host `g++` |
| OpenJOC voicing | `g++ -std=c++17 -O3 resonance/objects/voicing_test.cpp -o /tmp/test-voicing && /tmp/test-voicing` | Neutral/Music/Wide relative dB balance | Host `g++` |
| OpenJOC lifecycle | Built & run inside `resonance/objects/build.sh` | 128-packet synthetic fixture & malformed input | Host `g++` + Cargo/Rust |
| Prism room chat | `go -C resonance/rooms test -v ./...` | `/healthz`, `/v2` auth, one-time invites, isolation, close, oversize limit | Host Go 1.23+ |
| `ThetaProfile` | Compile `resonance/ThetaTest.kt` with patched `AudioBlock.kt` & `ThetaProfile.kt` via `kotlinc` | USB match rules & EQ dB gain at 44.1–192 kHz | `kotlinc` |
| `TuneCode` | Compile `resonance/TuneCodeTest.kt` with patched `TuneCode.kt` via `kotlinc` | 2,401 gain round-trips & malformed input rejection | `kotlinc` |
| Android unit tests | Executed in `resonance/build.sh` (`:app:testProdDebugUnitTest`) | `BitPerfectAudioSinkTest`, `JamInviteLinkTest`, `PartyHostOnlyControlTest`, `PartyQueueMoveTest` | JDK 17 + Android SDK |
| Emulator smoke | `bash resonance/smoke.sh prism Resonance-Prism-universal.apk` | Onboarding, IME, WAV, 5.1 E-AC-3, raw `.ec3`, OpenJOC JOC playback, `gfxinfo` | Android emulator API 36 + KVM |
| BitChord coexistence | `bash resonance/test-coexistence.sh` | Side-by-side install & audio switching vs official BitChord v1.11.1 | Android emulator API 36 + KVM |
| APK integrity | `apksigner verify`, `aapt dump badging`, `unzip -Z1` (`libresonance.so`), `readelf -Ws` (`libffmpegJNI.so`) | Signature, package ID, ABIs, native symbols | Android build-tools + binutils |

## Rules for Reporting Results

- Always separate **host tests**, **emulator results**, and **physical-device measurements**.
- Never fabricate benchmarks or claim a build/test passed without running it and checking its exit code and output.
