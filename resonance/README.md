## Resonance Prism · BitChord 1.11.1

[William Kery’s fork](https://github.com/williamkery2009/Mochy-Music-bitchord/tree/resonance-prism) combines [BitChord by Kushagra Singh](https://github.com/kushagrasinghx/BitChord/tree/7fea3d11b6e76d142ff78ce36fd24034c820cac0) with audio effects adapted from [Mochy Music by realidkroo](https://github.com/realidkroo/Mochy-Music). The original BitChord artwork and Settings links remain. The [root credits](../README.md#credits-and-licenses) link to the original documentation and complete contributor list. The Orchard-derived transition code retains its AGPL notices. See the project licenses and individual source headers.

### What changed

- **Playback** uses official BitChord 1.11.1, including updated YouTube stream resolution, background lyric support, queue controls, and karaoke. The official AutoMix controller, model management, analyzer, vocal tracking and transition planner are unchanged. Use the AutoMix toggle in the queue. Model downloads require a network connection.
- **Home** uses your monthly Replay songs, with all-time history as a fallback, plus signed-in recent plays. Listen again feeds Speed Dial. Up to four different artists seed track radios. Each recommendation row has up to twelve songs, with a maximum of three per artist. Songs already in the listening sample or another recommendation row are excluded. Pull down to refresh after playing songs from Search.
- **Discovery** skips generic regional shelves and country-based genre preferences. You can still open a category yourself. Provider radios may suggest any language. Private local file paths are excluded from radio seeds. Online recommendations need a connection and enough listening history.
- **Karaoke** can try stem separation on more 64-bit phones. The fixed eight-core check is removed. Phones below the previous memory cutoff can qualify with 1.5 GB of available memory above Android’s low-memory threshold at startup. The official speed test still turns off separation if the phone falls behind.
- **Stereo vocal reduction** in Playback settings runs without a model. It attenuates the center of stereo audio by up to about 12 dB and preserves the side signal. Centered instruments may also become quieter. Turn off Karaoke and use processed playback for this effect. Mono, multichannel and direct bit-perfect paths bypass it.
- **Output limits** still apply. The standard FFmpeg E-AC-3 decoder plays the channel bed. The separate OpenJOC path below handles compatible object streams. True bit-perfect output, DAC controls, display rates and hardware-specific Android APIs depend on the phone and connected device. Account and provider requirements remain in effect.

### Personal tunes

**Listeners** can open Request a tune from Settings or Equalizer. The request opens a draft addressed to William. Sending it shares your email address and the details you enter with the maintainer. The app does not upload a library, credentials, listening history or device identifiers. Replies are manual. You can copy the request into another email client if needed.

**To reply** open Equalizer, select Manual and adjust the seven sliders. Choose **Request a tune → Share manual EQ → Copy code**. Paste the code into your reply. Only manual EQ gains are shared, so mention any recommended USB or spatial settings separately.

An example flat curve is `RP1:0,0,0,0,0,0,0`. Values are dB at 60, 150, 400, 1000, 2500, 6000 and 14000 Hz, limited to ±12 dB and rounded to hundredths. Review imported gains at low volume. Applying a valid code enables Manual EQ and saves one previous curve, mode and on/off setting. Later imports replace the undo point. A tune stays in effect across restarts and output changes until you change or disable EQ. Bit-perfect playback bypasses it.

### Redmi 13 5G

The performance preset runs once on model 2406ERN9CI or Redmi 13 5G. It requests the supported display rate nearest 120 Hz, enables High Performance, Liquid Glass, progressive blur, lyric blur and blending, and selects four-thread AutoMix analysis. Settings remain editable. Android may limit refresh rate or CPU speed under heat or battery restrictions.

Enable Karaoke in Playback settings and tap the mic in Lyrics. On processed stereo audio the vocals slider reduces the center signal while the model loads, when memory or speed is insufficient, or when the model has no data for that section. The label **Stereo vocal reduction** identifies this mode. The other three sliders appear when masks are available. For direct USB output switch off bit-perfect mode first. The manual center effect stays separate to avoid applying reduction twice.

On a phone, check that lowering Vocals quiets centered singing, restoring it brings the original back and skipping turns Karaoke off. Check the next ordinary transition with AutoMix enabled. Compare scrolling and lyric animation after ten minutes of playback to check for heat-related throttling.

### Portronics Conch Theta C

Search Settings for **Conch Theta C** on Redmi 13 5G. Balanced is selected for processed stereo USB audio identified as AB13X or Conch Theta. AB13X is a controller name shared by some other devices. Choose Off for a neutral comparison or Bass for a lighter earbud seal. Only use “Apply to all USB audio devices” if the USB product name is different. The profile bypasses speakers, Bluetooth, multichannel PCM and direct bit-perfect playback.

These are listening preferences, not measured corrections for an individual pair. On a 48 kHz stereo test signal Balanced adds 1.64 dB at 100 Hz and 0.73 dB at 2350 Hz, with a 0.69 dB cut at 330 Hz. Bass gives 2.91 dB at 100 Hz. OpenJOC gets a smaller adjustment so both presets can be used together. The filters work at the source rate before the final limiter. The player dithers the processed signal when converting to 16-bit PCM. There is no upsampling step in the preset. To repeat the isolated tests compile ThetaTest.kt with the patched AudioBlock.kt and ThetaProfile.kt using kotlinc and run its main function.

### Listening to Atmos mixes with headphones

On Redmi 13 5G, connect stereo headphones, disable bit-perfect output and enable both Dolby Atmos and Headphone surround. Reopen the track. The Atmos preference requests a mix when the source provides one. Check the audio pipeline for **OpenJOC · 7.1.4 → binaural**. This appears after object decoding produces audio. A source badge alone says nothing about the output.

[OpenJOC 0.22.1](https://github.com/chyinan/OpenJOC/tree/b7f807fc77f077056a71da1979e5166de289874c) processes compatible unencrypted 48 kHz E-AC-3 JOC access units. It reconstructs object signals and applies their metadata in a virtual 7.1.4 layout. University of York SADIE II D1 KU100 or D2 KEMAR measurements turn that scene into two headphone channels. This independent renderer has no Dolby certification. TrueHD, AC-4, protected streams and stereo upmixing are outside this path. Incompatible packets fall back to the channel mix. A seek resets the object session. A failed packet can cause a brief discontinuity.

On Redmi 13 5G, open **Settings → Atmos headphone sound**. Try the same chorus at a comfortable volume. Neutral keeps the original tonal balance. Music (default) gently lifts centered bass and vocal presence. Wide brings up the higher-frequency differences between the ears. The control follows playback after the buffered audio finishes. Compare KU100 and KEMAR by reopening the song after each change. These are two measured sets of directional filters. Neither is calibrated to your particular ears or earphones.

The 48 kHz object path keeps a separate filter and peak envelope for each deck. It looks ahead within already decoded audio, releases gain over about 90 ms and bypasses extra spatial, orbit and room effects. The controls do not affect stereo, direct USB playback or ordinary Dolby Digital Plus fallback. The app cannot add Atmos metadata to those sources.

The standard 5.1/7.1 renderer now applies the same gain as the stereo renderer to matching front channels. The object renderer adds 3 dB with stereo-linked peak protection. Start at a low listening volume. Different masters can still vary in loudness.

OpenJOC uses Apache 2.0. Copyright University of York for SADIE II. The APK includes the upstream license, data notices and attributions in assets/openjoc. A host test checks the 128-packet synthetic fixture and malformed input. The Android emulator also exercises this path on x86_64.

### Building this branch

Run `bash resonance/build.sh` from the repository root with JDK 17, Android SDK, NDK, CMake, NASM, readelf and stable Rust 1.89+ with rustup. The root Android project builds Mochy separately. The Resonance script checks out official BitChord at `7fea3d11b6e76d142ff78ce36fd24034c820cac0`, applies `official-1.11.1.patch` followed by `redmi.patch` `objects.patch`, `playback-fix.patch`, `connect-isolation.patch` `voicing.patch` `theta.patch`, `tunes.patch` and `branding.patch`, runs `brand.py` with Python 3 to label each language, builds OpenJOC, copies the spatial renderer, builds the emulator decoder and assembles the Android release under `build/out` as `Resonance-Prism-<abi>.apk`. Earlier patches below are historical. Do not apply them again.

The package remains `app.williamkery.resonance.prism`. CI uses temporary debug signing keys. If Android reports a signature mismatch, back up your library before uninstalling. An uninstall clears local history and preferences.

### Verification

The combined patch reproduced the edited source tree on a clean index. All 40 official common smart-playback tests passed in an isolated Kotlin runner. Twelve synthetic PCM checks covered mono bypass, center attenuation, side preservation and switching off at 44.1, 48 and 96 kHz. These checks do not test network recommendations or Android playback. Check the [Resonance workflow](https://github.com/williamkery2009/Mochy-Music-bitchord/actions/workflows/resonance.yml) for Android builds. Device listening and thermal performance still need a physical phone.

---

## Earlier Resonance development notes

# Resonance for Android
GPL-3.0. Run bash resonance/build.sh from this branch with JDK 17 and Android SDK (compile 37, NDK and CMake). This builds the complete BitChord phone project pinned to 06b658585891248bb7dafa117000b22540a96673 with the source changes in android.patch. Generated checkout lives under build/resonance.*. Outputs in build/out use the local Android debug key with R8 release optimizations. CI keys are temporary.

The 8D and Freeverb processors adapt Mochy Music EightDAudioProcessor and ReverbAudioProcessor under app/src/main/kotlin/com/mochyy/mochymusic/eq/audio at d7d5a6c47ba698ca155327acc73b081c71fb56d2 to the BitChord float pipeline. Both are opt-in and bypassed on direct bit-perfect routes. Search settings for Mochy. The native C++ raster library handles the artwork mesh and full blur with a Kotlin fallback. Compose and the original platform shaders handle animation and display. No service credentials are bundled. Automatic upstream APK updates are disabled to avoid package mismatch.

## 0.2.0 preview
Apply preview.patch after android.patch (build.sh does this automatically). The separate app.williamkery.resonance.preview package keeps the first install intact. Preview adds six playback adjustments and a reset action. Settings > Performance > Frame time samples the main window on demand. Displays mean and peak TOTAL_DURATION for each group of 30 measured frames. This does not measure screen refresh rate or separate dialog windows.

## 0.3.0 live
The live branch applies live.patch after preview.patch. Portrait Now Playing can show a spectrum or a waveform. Settings > Playback > Mochy visualizer controls this. Show over synced lines gives it priority. Tap the picture to open lyrics. Direct output routes that bypass the float processor retain the ordinary player. The probe works on a copy of playback samples in a bounded, in-memory ring. No recording permission or audio upload. Adapted from the Mochy Music AudioTap.kt in this repository. CI exercises local WAV playback on an isolated Android emulator.

## 0.4.0 motion
Apply motion.patch after live.patch. The package app.williamkery.resonance.motion can coexist with Live. The seek fill reads position in draw, the timestamps update on second boundaries, and lyric focus is cached between start and end events. The spectrum uses display-timed interpolation with separate worker analysis. The CI test measures an 18-second playback segment on the software emulator and attempts a comparison against the original Live APK from run 49214799817 while that artifact is available.

## 0.5.0 Studio
Apply studio.patch after motion.patch. The new app ID is app.williamkery.resonance.studio. Playback controls remain editable while a direct DAC is connected. To hear processing, select Switch to processed playback. The direct visualization tap reads accepted integer samples only and is independent of the effects. The Sources page can raise a quality cap explicitly. Add-on authorization and hardware checks remain in force.

Account integrations includes Last.fm setup for a personal API key and optional shared secret. Genre requests require opt-in there. These fields use the existing AuthStore and are outside settings backups. Clear them by signing out, opening setup, clearing the fields and saving.

### Dolby Atmos preference
atmos.patch follows studio.patch. Settings > Audio quality > Dolby Atmos now prefers a platform JOC decoder, accepts a platform E-AC-3 core decoder, then checks that the bundled FFmpeg renderer supports both MIME types. The software path plays the channel bed only. The source must supply the rendition and output hardware still determines rendering. Direct playback can be switched off explicitly from this row. Ordinary E-AC-3 is labelled Dolby Digital Plus. The generated emulator test is 5.1 E-AC-3 without JOC metadata.

The final decoder.patch rebuilds the x86_64 extension with NASM. Install nasm, readelf and Android NDK before building. ARM libraries remain as supplied upstream. The emulator reports the decoder name and Atmos capability in logcat for verification. No track names are logged by that diagnostic.

## 0.6.0 Space
Headphone surround renders decoded 5.1 and 7.1 channel beds at 44.1 or 48 kHz to two channels on the processed path. It assumes standard Android channel order and applies to all processed outputs, including speakers. Turn it off for a receiver. Stereo simulation is a separate opt-in. Bit-perfect routing bypasses both. This build does not interpret Dolby Atmos objects or heights. A source still needs to supply multichannel audio.

The filters are derived from the KEMAR measurements of Bill Gardner and Keith Martin, MIT Media Laboratory, 1994. Copyright 1994 MIT Media Laboratory. Regenerate with Python 3, NumPy, libmysofa and spatial/filters.py using MIT_KEMAR_normal_pinna.sofa. The renderer uses mirrored directions, horizontal diffuse-field compensation, a 128-tap window, and an attenuated centered LFE. Run g++ -O3 -std=c++17 spatial/test.cpp -o /tmp/test-space && /tmp/test-space from this directory.

## 0.7.0 Flow
Now Playing skips repeated FFT work while retaining attack and release smoothing. Its display clock sleeps after the bars settle. Stereo samples use a dedicated loop and the analyzer reads consecutive spans of the circular buffer. Empty lyrics are mounted on demand. The file opener offers the Android document picker when a file path is unreadable. The raw EC-3 test uses the app's external media directory, and checks for both active playback and a fresh 6-channel render after clearing logs. Playback from a shared folder also depends on the file manager providing read permission.

## 0.8.0 Pulse
Sources > Force Play finds the current recording on one enabled provider. The selected row restarts at zero in the current queue slot. A miss leaves playback intact. A later stream failure stops with an explicit error. The selection applies to the live queue entry and does not set a global preference. Normal source eligibility, output and account checks still apply. Local folders, WebDAV and SMB are libraries, outside the streaming resolver.

The player sheet requests the preferred supported display rate when performance mode is enabled. The two ambient effects share a bounded cache of 128px thumbnails. The cover itself retains its original resolution. Frame time now measures the average, P95 and missed deadlines over 60 reported frames on Android 12 and newer.

## 0.8.1 Pulse
Remove the signed-out Home banner. Account access remains available from the profile and the optional connection step. Welcome uses one keyboard inset adjustment, a stable heading, and scrollable overflow for short windows. Restore the previous soft input mode after setup. The Android smoke test captures the name field before focus, with a visible keyboard, after typing and after skipping sign-in.

## 0.9.0 Prism
New adaptive launcher artwork with separate foreground, dark gradient background and themed icon. The welcome and shared UI use a monochrome version of the same play aperture. The animated gradient reuses radial brushes when just the positions change and reads tint animation values during draw. Palette cycling and drift pause offscreen. Full resolution and original blur and falloff remain.

### Force Play and switching players

The Sources screen now receives the active player and current track so its
Force Play buttons can be used during playback. Switching sources keeps the
queue entry's position and metadata. A provider still has to be enabled,
available at the current quality setting, and able to serve a matching track.

Exclusive USB/AAudio output is released shortly after pausing, instead of
holding the route for 30 seconds. To check switching on a real device, start
with ordinary Android audio in both apps. Then repeat with only one app using
exclusive output. This change does not establish the cause of either app's
reported crash.

### Running alongside official BitChord

Reproduced on Android 16: the second app could exit with a Connect server bind
error even before music played. Resonance now requests an OS-assigned Connect
port and advertises the actual port via mDNS. The official app retains its own
default port. The fork's desktop discovery now depends on mDNS; a client
hard-coded to BitChord's default port will not find Resonance by that port.
