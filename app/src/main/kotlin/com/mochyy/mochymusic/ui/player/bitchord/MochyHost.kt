// Android host adapter for the original BitChord sharedUi player. GPL-3.0.
package com.mochyy.mochymusic.ui.player.bitchord

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.music.bitchord.data.lyrics.LyricLine
import com.music.bitchord.data.lyrics.LyricsSource
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.settings.*
import com.music.bitchord.ui.player.*
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.player.styles.StyleActions
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.*
import kotlin.math.roundToInt

internal class PhoneSettings : PlayerSettingsSource {
    override val animatedCanvas = MutableStateFlow<Boolean>(false)
    override val audioQualityCellular = MutableStateFlow<AudioQuality>(AudioQuality.LOSSLESS)
    override val audioQualityWifi = MutableStateFlow<AudioQuality>(AudioQuality.LOSSLESS)
    override val canvasOverCellular = MutableStateFlow<Boolean>(false)
    override val fullBleedArtwork = MutableStateFlow<Boolean>(true)
    override val showTotalDuration = MutableStateFlow<Boolean>(false)
    override val hideSongStatus = MutableStateFlow<Boolean>(false)
    override val hideLyricsPreview = MutableStateFlow<Boolean>(false)
    override val showQueueHistory = MutableStateFlow<Boolean>(false)
    override val hideVolumeBar = MutableStateFlow<Boolean>(false)
    override val hideStatusBar = MutableStateFlow<Boolean>(false)
    override val lastPlayerScreen = MutableStateFlow<LastPlayerScreen>(LastPlayerScreen.MAIN)
    override val playerTheme = MutableStateFlow<PlayerTheme>(PlayerTheme.DEFAULT)
    override val lyricsBlur = MutableStateFlow<Boolean>(true)
    override val lyricsOffsetMs = MutableStateFlow<Int>(0)
    override val lyricsSourceOrder = MutableStateFlow<List<LyricsSource>>(LyricsSource.offered)
    override val meteredConnection = MutableStateFlow<Boolean?>(null)
    override val streamCeilingOverride = MutableStateFlow<AudioQuality?>(null)
    override val preferUsbDac = MutableStateFlow<Boolean>(false)
    override val disableSpotifyCanvas = MutableStateFlow<Boolean>(true)
    override val prioritizeSpotifyCanvas = MutableStateFlow<Boolean>(false)
    override val reduceAnimation = MutableStateFlow<Boolean>(!android.animation.ValueAnimator.areAnimatorsEnabled())
    override val reduceDynamicBlur = MutableStateFlow(false)
    override val disableBlendEffects = MutableStateFlow(false)
    override val showNerdStats = MutableStateFlow<Boolean>(false)
    override val showBestPart = MutableStateFlow<Boolean>(false)
    override val showListenTogetherButton = MutableStateFlow<Boolean>(false)
    override val smartAnalysis = MutableStateFlow<SmartAnalysis>(SmartAnalysis())
    override val automixDetail = MutableStateFlow<String?>(null)
    override val smartFadeEnabled = MutableStateFlow<Boolean>(false)
    override val smartMixInProgress = MutableStateFlow<Boolean>(false)
    override val smartMixBlend = MutableStateFlow<MixBlend?>(null)
    override val smartMixView = MutableStateFlow<MixTransitionView?>(null)
    override val smartMixProgress = MutableStateFlow<Float>(0f)
    override val smartMixPreview = MutableStateFlow<MixTransitionView?>(null)
    override val smartTransitionWindow = MutableStateFlow<TransitionWindow?>(null)
    override val spotifyCanvasAutoHide = MutableStateFlow<Boolean>(true)
    override val syncedLyrics = MutableStateFlow<Boolean>(true)
    override val translationLanguage = MutableStateFlow<String>("")
    override val versionAlignmentInProgress = MutableStateFlow<Boolean>(false)
    var saveOffset: ((Int) -> Unit)? = null
    override fun setLastPlayerScreen(value: LastPlayerScreen) { lastPlayerScreen.value = value }
    override fun setLyricsOffsetMs(value: Int) {
        lyricsOffsetMs.value = value
        saveOffset?.invoke(-value)
    }
    override fun setMixViewOpen(open: Boolean) = Unit
}

internal class MochyHost(private val app: Context) : PlayerHost, com.music.bitchord.ui.AppUiHost {
    override val swipeToPlayNext = MutableStateFlow(true)
    override val pinnedPlaylists = MutableStateFlow(emptyList<String>())
    override val librarySort = MutableStateFlow(LibrarySort.DEFAULT)
    private val downloads = staticCompositionLocalOf<StateFlow<Set<String>>> { MutableStateFlow(emptySet()) }

    @Composable fun ShareDownloads(content: @Composable () -> Unit) {
        val db = com.mochyy.mochymusic.LocalDatabase.current
        val scope = rememberCoroutineScope()
        val ids = remember(scope, db) {
            db.downloadedSongsByNameAsc().map { rows -> buildSet<String> { for (row in rows) add(row.id) } }
                .flowOn(kotlinx.coroutines.Dispatchers.Default)
                .stateIn(scope, SharingStarted.WhileSubscribed(3000), emptySet())
        }
        CompositionLocalProvider(downloads provides ids, content = content)
    }

    @Composable override fun downloadedIds(): Set<String> = downloads.current.collectAsState().value

    override val settings = PhoneSettings()
    @Composable override fun rememberPlayerFrost(): PlayerFrost? = rememberPhoneFrost()
    var actions: StyleActions? = null
    // Read the requested language on demand instead of running two collectors per lyric.
    @Volatile var lyricSource: Pair<String, List<com.mochyy.mochymusic.lyrics.LyricsEntry>>? = null
    private suspend fun reading(id: String, romanized: Boolean): List<LyricLine>? {
        val source = lyricSource?.takeIf { it.first == id } ?: return null
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            var found = false
            val result = source.second.map { entry ->
                val value = if (romanized) entry.romanizedTextFlow.value else entry.translatedTextFlow.value
                if (!value.isNullOrBlank()) found = true
                LyricLine(entry.time, value ?: entry.text)
            }
            result.takeIf { found && lyricSource === source }
        }
    }
    private val audio = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    override val party = MutableStateFlow(PartyUi())
    override val outputFormat = MutableStateFlow(OutputFormatUi())
    override val volume = object : SystemVolume {
        private var steps = 1
        private var currentStep = -1
        override val level = MutableStateFlow(0f)
        override fun refresh() {
            steps = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            currentStep = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
            level.value = currentStep.toFloat() / steps
        }
        override fun set(level: Float) {
            val step = (level.coerceIn(0f, 1f) * steps).roundToInt()
            if (step == currentStep) return
            runCatching { audio.setStreamVolume(AudioManager.STREAM_MUSIC, step, 0) }
            refresh()
        }
    }
    override fun cachedCanvas(song: Song) = null
    override suspend fun canvasFor(song: Song) = null
    @Composable override fun CanvasVideo(spec: CanvasVideoSpec, modifier: Modifier) = Unit
    @Composable override fun rememberRemoteArtworkUrl(song: Song?) = song?.thumbnailUrl
    @Composable override fun rememberAudioOutputs(): List<AudioOutputDevice> {
        var devices by remember { mutableStateOf(emptyList<AudioOutputDevice>()) }
        DisposableEffect(audio) {
            fun update() {
                val connected = audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).mapNotNull { device ->
                    val kind = when (device.type) {
                        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> AudioOutputKind.PHONE
                        AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> AudioOutputKind.USB
                        AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> AudioOutputKind.WIRED
                        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLE_HEADSET -> AudioOutputKind.BLUETOOTH
                        AudioDeviceInfo.TYPE_HDMI -> AudioOutputKind.HDMI
                        else -> return@mapNotNull null
                    }
                    AudioOutputDevice(device.id, device.productName.toString(), kind)
                }
                val routes = if (android.os.Build.VERSION.SDK_INT >= 33) runCatching { audio.getAudioDevicesForAttributes(
                    android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_MEDIA).build()
                ).map { it.id } }.getOrDefault(emptyList()) else emptyList()
                devices = connected.map { it.copy(isActive = it.id in routes || connected.size == 1) }
            }
            val listener = object : android.media.AudioDeviceCallback() {
                override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = update()
                override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = update()
            }
            audio.registerAudioDeviceCallback(listener, null)
            update()
            onDispose { audio.unregisterAudioDeviceCallback(listener) }
        }
        return devices
    }
    @Composable override fun rememberOutputPicker(onOpen: () -> Unit): () -> Unit =
        { actions?.onOpenSheet?.invoke(SheetKind.Output) }
    override fun selectAudioOutput(id: Int?) { actions?.onOpenSheet?.invoke(SheetKind.Output) }
    override suspend fun translateLyrics(trackId: String, lines: List<LyricLine>, targetLanguageTag: String) =
        reading(trackId, false)?.let { LyricsTranslationResult.Translated(it) } ?: LyricsTranslationResult.Unavailable
    override suspend fun romanizeLyrics(trackId: String, lines: List<LyricLine>, targetLanguageTag: String) =
        reading(trackId, true)?.let { LyricsRomanizationResult.Romanized(it) } ?: LyricsRomanizationResult.Unavailable
    override fun showMessage(message: String) {
        android.os.Handler(app.mainLooper).post { Toast.makeText(app, message, Toast.LENGTH_SHORT).show() }
    }
    @Composable override fun AudioPipelineDialog(hazeState: HazeState, isPlaying: Boolean, onDismiss: () -> Unit) {
        LaunchedEffect(Unit) { onDismiss(); actions?.onOpenSheet?.invoke(SheetKind.StreamInfo) }
    }
}
