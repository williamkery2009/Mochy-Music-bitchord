// Mochy Music by realidkroo + BitChord by kushagrasinghx, GPL-3.0.
// Only the data and event bridge lives here. The phone UI comes from sharedUi.
package com.mochyy.mochymusic.ui.player.bitchord

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import coil3.compose.AsyncImage
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.Player
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.constants.InfiniteQueueKey
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.player.styles.*
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberPreference
import com.music.bitchord.data.NerdStats
import com.music.bitchord.data.model.*
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.AppUi
import com.music.bitchord.ui.LyricsProviderState
import com.music.bitchord.ui.player.OutputFormatUi
import com.music.bitchord.ui.player.PlayerPlatform
import com.music.bitchord.ui.player.NowPlayingScreen as OriginalPlayer
import com.music.bitchord.ui.theme.PhoneTheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.mochyy.mochymusic.ui.player.models.QueueState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.withContext

private var installedHost: MochyHost? = null

@Composable
internal fun NowPlayingScreen(actions: StyleActions, modifier: Modifier, preview: Boolean) {
    val connection = LocalPlayerConnection.current ?: return
    // Selector cards must never mount another player or install platform callbacks.
    if (preview) {
        val track by connection.uiState.trackInfo.collectAsState()
        Column(modifier.background(Color(0xff141414))) {
            AsyncImage(model = track.thumbnailUrl, contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().weight(1f))
            Column(Modifier.padding(24.dp)) {
                Text(track.title, color = Color.White, fontSize = 20.sp, maxLines = 1)
                Text(track.artist, color = Color.LightGray, fontSize = 16.sp, maxLines = 1)
                Spacer(Modifier.height(24.dp))
                Box(Modifier.fillMaxWidth().height(3.dp).background(Color.Gray))
                Text("BitChord", color = Color.LightGray, modifier = Modifier.padding(vertical = 24.dp))
            }
        }
        return
    }
    val showing = rememberStyleShowing()
    val visible by remember(showing) { derivedStateOf { showing() } }
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (!lifecycle.isAtLeast(Lifecycle.State.STARTED)) return
    val app = LocalContext.current.applicationContext
    val cache = remember(connection) { LastQueue() }
    if (!visible) {
        val mini by connection.uiState.trackInfo.collectAsState()
        LaunchedEffect(mini.thumbnailUrl) {
            val url = mini.thumbnailUrl?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
            kotlinx.coroutines.delay(600)
            try {
                com.music.bitchord.ui.player.warmMochyPlayer(app, url)
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // Optional warm-up. The normal image loader owns retries and fallback.
            }
        }
        return
    }
    val host = remember(app) {
        installedHost ?: MochyHost(app).also {
            PlayerPlatform.install(it)
            AppUi.install(it)
            installedHost = it
        }
    }
    val track by connection.uiState.trackInfo.collectAsState()
    val metadata by connection.mediaMetadata.collectAsState()
    val state by connection.uiState.transportState.collectAsState()
    // Publish queue actions and rows together so callbacks never index a different snapshot.
    val initial = remember(connection) { cache.match(connection.queueSnapshot.value) }
    val mapped by produceState(initial, connection) {
        connection.queueSnapshot.collectLatest { snapshot ->
            val previous = cache.last
            val rows = if (snapshot.items === previous.first.items) previous.second else
                withContext(Dispatchers.Default) {
                    if (snapshot.items == previous.first.items) previous.second else snapshot.toPlayerRows()
                }
            cache.last = snapshot to rows
            value = cache.last
        }
    }
    val (queue, songs) = mapped
    val duration = rememberDurationMs()
    val (autoplay) = rememberPreference(InfiniteQueueKey, defaultValue = true)
    val id = track.mediaId
    val position = remember(connection) {
        PlaybackPosition().apply {
            report(connection.uiState.progressState.value.position.coerceAtLeast(0), isPlaying = state.isPlaying)
        }
    }
    val captions = key(id) { rememberCaptions(id, host) }
    val current = queue.currentIndex
    val song = remember(track, metadata, duration, songs, current) {
        val info = metadata?.takeIf { it.id == id }
        val slot = songs.getOrNull(current)?.takeIf { it.videoId == id }
        Song(id, track.title, track.artist, track.thumbnailUrl, durationText = makeTimeString(duration),
            artistId = info?.artists?.firstOrNull()?.id,
            artists = info?.artists.orEmpty().map { ArtistRef(it.name, it.id) },
            albumId = info?.album?.id, albumName = track.album, isExplicit = info?.explicit,
            localUri = info?.localUri, queueEntryId = slot?.queueEntryId, queueTier = slot?.queueTier ?: QueueTier.CONTEXT)
    }
    DisposableEffect(connection, actions, id) {
        host.actions = actions
        host.settings.saveOffset = { ms -> connection.database.query { updateLyricsOffset(id, ms) } }
        NerdStats.onTrackTransition(id)
        onDispose {
            host.actions = null
            host.settings.saveOffset = null
        }
    }
    key(id) { SyncStreamDetails(host, id) }
    DisposableEffect(host) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) {
                if (intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1) ==
                    android.media.AudioManager.STREAM_MUSIC) host.volume.refresh()
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(app, receiver,
            android.content.IntentFilter("android.media.VOLUME_CHANGED_ACTION"),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
        host.volume.refresh()
        onDispose { app.unregisterReceiver(receiver) }
    }
    // Transport intent remains "play" while buffering. Hold the interpolated
    // lyric clock until Media3 reports a ready stream again.
    val advancing = state.isPlaying && state.playbackState == Player.STATE_READY
    LaunchedEffect(connection, id, state.isPlaying, advancing) {
        position.advancing = advancing
        position.seeks++
        var previous = -1L
        var lastSeek = position.seeks
        connection.uiState.progressState.collect { sample ->
            val now = sample.position.coerceAtLeast(0)
            val requested = lastSeek != position.seeks
            if (!requested && previous >= 0 && (now < previous - 200 || now > previous + 1500)) position.seeks++
            // BitChord interpolates the playhead between reports.
            if (!requested && previous >= 0 && (now == previous ||
                (advancing && now - previous in 1L..199L))) return@collect
            lastSeek = position.seeks
            position.report(now, isPlaying = state.isPlaying)
            previous = now
        }
    }
    val latestSong by rememberUpdatedState(song)
    val seek: (Long) -> Unit = { target ->
        val ms = target.coerceIn(0L, (connection.uiState.progressState.value.duration - 1).coerceAtLeast(0L))
        position.seeks++
        connection.seekTo(ms)
        position.report(ms, isPlaying = state.isPlaying)
    }
    val providers = remember(captions.source) { captions.source?.let { mapOf(it to LyricsProviderState.FOUND) }.orEmpty() }
    host.ShareDownloads {
        PhoneTheme {
            BoxWithConstraints(modifier) {
                OriginalPlayer(
                    song = song, isPlaying = state.isPlaying,
                    isLoading = state.playbackState == Player.STATE_BUFFERING,
                    position = position, durationMs = duration, audioVersionSwitching = false,
                    qualityUpgraded = false, queue = songs, queueIndex = current,
                    hasPrevious = state.canSkipPrevious, hasNext = state.canSkipNext,
                    repeatMode = state.repeatMode, shuffleEnabled = state.shuffleModeEnabled,
                    autoplayEnabled = autoplay, signedIn = false, accountName = null,
                    likeStatus = if (track.liked) LikeStatus.LIKE else LikeStatus.INDIFFERENT,
                    onToggleLike = { connection.toggleLike() },
                    onPlayPause = {
                        if (state.playbackState == Player.STATE_ENDED) {
                            connection.player.seekTo(0, 0)
                            connection.player.playWhenReady = true
                        } else connection.togglePlayPause()
                    },
                    onNext = { connection.seekToNext() }, onPrevious = { connection.seekToPrevious() },
                    previousRestarts = { position.positionMs > connection.player.maxSeekToPreviousPosition || !state.canSkipPrevious },
                    currentPlaybackSong = { latestSong }, onBlockedControl = { host.showMessage("Playback control unavailable") },
                    onSeek = seek, onSeekFraction = { seek((it * connection.uiState.progressState.value.duration).toLong()) },
                    onToggleShuffle = { connection.toggleShuffle() }, onCycleRepeat = { connection.toggleRepeat() },
                    onToggleAutoplay = { connection.setInfiniteQueueEnabled(!autoplay) },
                    onJumpTo = { index -> queue.items.getOrNull(index)?.let { connection.playQueueItem(it.uid) } },
                    onRemoveFromQueue = { index -> queue.items.getOrNull(index)?.let { connection.removeQueueItems(listOf(it.uid)) } },
                    onMoveInQueue = { from, to ->
                        val moved = queue.items.getOrNull(from)
                        val after = queue.items.getOrNull(if (from < to) to else to - 1)
                        if (moved != null && after != null) connection.moveQueueItem(moved.uid, after.uid)
                    },
                    onClearQueue = { connection.removeQueueItems(queue.items.drop(current + 1).map { it.uid }) },
                    onQueueRemoveEntries = { selected ->
                        connection.removeQueueItems(selected.mapNotNull { it.queueEntryId?.toIntOrNull() })
                    },
                    onQueueSwipeToQueue = { index, _ ->
                        val item = queue.items.getOrNull(index)
                        if (item != null) connection.playQueueItemNext(item.uid)
                        item != null
                    },
                    onQueueSongMenu = { index, _ -> if (index == current) actions.onOtherMenu() else actions.onQueue?.invoke() },
                    onQueueBulkAction = { _, _ -> actions.onQueue?.invoke(); false },
                    onQueueAddAllToPlaylist = { actions.onQueue?.invoke() },
                    onOpenMenu = actions.onOtherMenu, onOpenAlbum = actions.onOpenAlbum,
                    onOpenArtist = { artist, _ -> artist?.let(actions.onOpenArtist) ?: actions.onOtherMenu() },
                    onOpenPlaybackSource = { actions.onQueue?.invoke() },
                    onListenTogether = { actions.onOpenSheet?.invoke(SheetKind.Devices) },
                    lyrics = captions.lines, lyricsSource = captions.source, lyricsProviderStates = providers,
                    onSelectLyricsProvider = { actions.onOpenSheet?.invoke(SheetKind.LyricsProvider) },
                    lyricsUnavailable = captions.missing, lyricsOffsetOpen = false, onDismissLyricsOffset = {},
                    windowWidth = maxWidth, windowHeight = maxHeight,
                )
            }
        }
    }
}

private fun QueueState.toPlayerRows() = items.map { item ->
    Song(item.mediaId, item.title, item.artist, item.artworkUri?.toString(),
        durationText = item.duration.takeIf { it > 0 }?.let { makeTimeString(it) },
        queueEntryId = item.uid.toString(),
        queueTier = when {
            item.isAutoplay -> QueueTier.AUTOPLAY
            item.isManual -> QueueTier.USER_QUEUE
            else -> QueueTier.CONTEXT
        })
}


// Retain only the last converted queue for the lifetime of this player style.
private class LastQueue {
    var last = QueueState() to emptyList<Song>()
    fun match(snapshot: QueueState) = if (snapshot.items === last.first.items)
        snapshot to last.second else QueueState() to emptyList<Song>()
}

// Keep format/offset updates out of the full-screen composition.
@Composable
private fun SyncStreamDetails(host: MochyHost, id: String) {
    val connection = LocalPlayerConnection.current ?: return
    val offset by connection.lyricsOffsetMs.collectAsState()
    val format by connection.currentFormat.collectAsState(initial = null)
    val facts by remember(connection, id) { connection.streamFacts(id) }.collectAsState(initial = null)
    LaunchedEffect(id, offset) { host.settings.lyricsOffsetMs.value = -offset }
    LaunchedEffect(id, facts, format) {
        val stream = format?.takeIf { it.id == id && facts?.fromModule != true }
        host.outputFormat.value = OutputFormatUi(facts?.describe(stream).orEmpty())
        val mime = when (val codec = facts?.codec?.lowercase()) {
            null -> stream?.mimeType
            "dolby atmos" -> "audio/eac3-joc"
            else -> "audio/$codec"
        }
        NerdStats.publish(NerdStats.Snapshot(mime, stream?.bitrate?.div(1000),
            facts?.sampleRate ?: stream?.sampleRate, null, mediaId = id), NerdStats.currentGeneration)
    }
}
