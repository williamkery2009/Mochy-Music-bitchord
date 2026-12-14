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
