# Resonance Personal · Android 0.10.0

Resonance combines the BitChord player and interface with audio effects adapted from Mochy Music. This page covers the Resonance changes. The [original Mochy Music documentation](../README.md#original-mochy-music-documentation) follows the fork introduction.

## Getting started

Install the ARM64 APK on a Redmi 13 5G. The universal APK also contains the other supported architectures. Personal uses `app.williamkery.resonance.personal` so Prism can stay installed. Android keeps their settings, downloads and local listening records separate. Keep the older app if you need its data. Release builds from this development workflow use debug signing.

1. Choose a display name. Google sign-in is optional.
2. Open Search and play a favorite song for at least 30 seconds. Return to Home or pull down to refresh.
3. Try another artist to give discovery a second point of comparison. If you sign in, recent YouTube Music listens and library likes can help populate Home.

## How Home chooses songs

The Android Home tab no longer loads the location-based feed or its continuation pages. It starts with Replay listening records, then includes account history and liked songs when available. A counted play or at least 30 seconds of accumulated listening qualifies a local record. Known dislikes are excluded. The recent shelf uses this combined taste profile and may include favorites played earlier.

Up to three different artists supply radio seeds. **More from your artists** shows unheard titles by familiar artists. **New artists for you** requires the artist to appear in at least two seed queues. Lists rotate artists, cap each at four tracks and deduplicate by ID and normalized artist and title. Top Picks keeps artist and release cards tied to the profile. Empty sections disappear.

The filter checks script and common language and industry labels in text metadata. It cannot identify the sung language of every romanized song and can exclude a multilingual title. The filter applies to Home. Search, Explore, saved music and manually opened stations remain available. If discovery is offline or there are no good matches, Home can show only your profile tracks or a search prompt.

Replay records stay in app storage. Discovering songs uses YouTube Music radio requests. Matching a module track can send a title and artist query. The app does not pass a local file path to radio as a seed.

## AutoMix

Enable AutoMix in playback settings. The smart planner limits an incoming cue to the earlier of 6% or eight seconds for tracks with a known duration. For unknown lengths, the ceiling is eight seconds. It checks more exit points for competing vocals, penalizes unnecessary early exits, and shortens the overlap when both songs have high vocal probability. If analysis is missing, the default fallback is four seconds unless the user has set a fade. Standard crossfade and manually curated queue order remain separate.

## Sources and output

- **Force Play** in Sources restarts the current track on the selected provider while keeping the queue. The provider must be enabled and able to serve the recording. A failed lookup leaves playback in place. If an opened stream fails, choose another provider.
- **Headphone surround** renders decoded 5.1 or 7.1 at 44.1 or 48 kHz to stereo. The stereo speaker effect is optional. Bit-perfect playback bypasses processing. E-AC-3 decoding supplies channel audio. Dolby Atmos object and height rendering are outside this implementation.
- **Frame time** reports mean and 95th-percentile render times. Late frames are shown when Android exposes frame deadlines. A requested refresh rate depends on system and display support.

## Build and verification

Use [the Resonance workflow](../.github/workflows/resonance.yml) on the resonance-personal branch. With JDK 17, the Android SDK, NDK, CMake and NASM installed, run `bash resonance/build.sh` at the repository root. It checks out [BitChord at 06b6585](https://github.com/kushagrasinghx/BitChord/tree/06b658585891248bb7dafa117000b22540a96673), applies the ordered patches including personal.patch and copies the spatial renderer. APKs go to build/out. The repository root Gradle project is Mochy Music.

The workflow verifies APK signatures, launches Android 16, tests setup and checks WAV and Dolby Digital Plus playback. Live music providers, recommendation quality, headphone listening and physical-device frame pacing require separate checks. See the [development notes](README.md) for earlier releases and renderer details.

## Credits

- [BitChord](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh and contributors supplies the interface, playback foundation, original launcher artwork and in-app logo.
- [Mochy Music](https://github.com/realidkroo/Mochy-Music) by realidkroo and contributors supplies the parent project and audio effect adaptations.
- [Orchard](https://github.com/SFG5453/Orchard) by SFG545 is credited in the original AutoMix sources. Retain the AGPL notices on those files and the upstream project licenses.
- KEMAR measurements by Bill Gardner and Keith Martin, MIT Media Laboratory, 1994. Copyright 1994 MIT Media Laboratory.

Resonance is an independent modification. The upstream authors retain their credits, artwork and license notices.
