// Adapted 2026-12-13 from kushagrasinghx/BitChord NowPlayingScreen and PlayerControls (GPL-3.0).
package com.mochyy.mochymusic.ui.player.bitchord

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.component.GlassState
import com.mochyy.mochymusic.ui.component.glassRoot
import com.mochyy.mochymusic.ui.component.FrostedChromeGlass
import com.mochyy.mochymusic.ui.player.*
import com.mochyy.mochymusic.ui.player.styles.*
import com.mochyy.mochymusic.utils.makeTimeString
import kotlinx.coroutines.delay

private enum class Page { Art, Lyrics, Queue }

@Composable
internal fun NowPlayingScreen(actions: StyleActions, modifier: Modifier, preview: Boolean) {
    val connection = LocalPlayerConnection.current ?: return
    val track by connection.uiState.trackInfo.collectAsState()
    val transport by connection.uiState.transportState.collectAsState()
    val showing = rememberStyleShowing()
    val visible = !preview && showing() && rememberIsForeground()
    var page by remember { mutableStateOf(Page.Art) }
    val lyrics = page == Page.Lyrics
    var hidden by remember { mutableStateOf(false) }
    var touched by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    val accessibility = androidx.compose.ui.platform.LocalAccessibilityManager.current
    LaunchedEffect(page, visible, tick, touched, track.mediaId) {
        if (!touched) hidden = false
        if (lyrics && visible && !touched) {
            delay(accessibility?.calculateRecommendedTimeoutMillis(5000L, true, true, true) ?: 5000L)
            hidden = true
        }
    }
    if (!preview) BackHandler(visible && page != Page.Art) { page = Page.Art }
    val artScale = animateFloatAsState(
        if (transport.isPlaying || page != Page.Art) 1f else 0.86f,
        spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "artScale"
    )
    val open = animateFloatAsState(if (page == Page.Art) 0f else 1f, tween(370), label = "sleeve")
    Box(modifier.background(Color(0xff181820)).pointerInput(lyrics) {
        if (!lyrics) return@pointerInput
        try {
            awaitEachGesture {
                awaitFirstDown(false, PointerEventPass.Initial)
                touched = true
                do {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                } while (event.changes.any { it.pressed })
                touched = false
                tick++
            }
        } finally { touched = false }
    }) {
        val glass = remember { GlassState() }
        MeshGradientBackground(rememberArtworkColors(track.thumbnailUrl),
            modifier = Modifier.glassRoot(glass) { visible && !hidden }, trackKey = track.mediaId,
            animated = visible, paused = !transport.isPlaying)
        BoxWithConstraints(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 30.dp)) {
            val wide = maxWidth > maxHeight
            val compact = maxHeight < 620.dp || page != Page.Art
            val panel = if (wide) maxWidth * 0.46f else maxWidth
            val controlsWidth = if (wide) maxWidth - panel - 24.dp else panel
            val controlsHeight = if (maxHeight < 370.dp) 180.dp else if (compact) 232.dp else 278.dp
            val artControls = if (maxHeight < 370.dp) 180.dp else if (maxHeight < 620.dp) 232.dp else 278.dp
            val slot = if (wide) maxHeight - 44.dp else maxHeight - artControls - 44.dp
            val fullArt = minOf(panel, slot - if (wide) 0.dp else 80.dp).coerceAtLeast(54.dp)
            val side = lerp(fullArt, 54.dp, open.value)
            val top = lerp(((slot - fullArt - if (wide) 0.dp else 80.dp) / 2).coerceAtLeast(0.dp), 0.dp, open.value)
            Box(Modifier.align(Alignment.TopCenter).size(64.dp, 36.dp)
                .clickable(onClickLabel = "Minimize player", onClick = actions.onClose), Alignment.Center) {
                Box(Modifier.size(36.dp, 5.dp).background(Color.White.copy(.4f), CircleShape))
            }
            Box(Modifier.offset(x = (panel - side) / 2 * (1f - open.value), y = top + 36.dp)
                .size(side).graphicsLayer { scaleX = artScale.value; scaleY = artScale.value }
                .shadow(15.dp, RoundedCornerShape(8.dp)).background(Color(0xff302d37))
                .clickable(onClickLabel = if (lyrics) "Show artwork" else "Toggle lyrics") {
                    page = if (page == Page.Art) Page.Lyrics else Page.Art
                }, Alignment.Center) {
                Crossfade(track.thumbnailUrl, animationSpec = tween(380), label = "cover") { url ->
                    AsyncImage(url, track.album, Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                        error = painterResource(R.drawable.music_note), fallback = painterResource(R.drawable.music_note))
                }
            }
            val titleX = lerp(if (wide) panel + 24.dp else 0.dp, 66.dp, open.value)
            val titleY = lerp(if (wide) ((maxHeight - artControls - 60.dp) / 2).coerceAtLeast(0.dp)
                else top + fullArt + 56.dp, 34.dp, open.value)
            Row(Modifier.offset(titleX, titleY).width(lerp(controlsWidth, panel - 66.dp, open.value)).height(60.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(track.title, Modifier.basicMarquee(), Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(track.artist, Modifier.basicMarquee(), Color.White.copy(.65f), fontSize = 20.sp, maxLines = 1)
                }
                if (page == Page.Art && controlsWidth > 235.dp)
                    Glyph(if (track.liked) R.drawable.ic_np_star_filled else R.drawable.ic_np_star,
                        if (track.liked) "Unlike" else "Like", 19.dp, 40.dp, disc = true) { connection.toggleLike() }
                Glyph(R.drawable.more_horiz, "Player menu", 21.dp, 40.dp, disc = true, click = actions.onOtherMenu)
            }
            if (page != Page.Art) {
                val bottom = if (wide || hidden) 0.dp else controlsHeight
                Box(Modifier.width(panel).graphicsLayer { alpha = open.value }.fillMaxHeight().padding(top = 102.dp, bottom = bottom)) {
                    if (lyrics) SyncedLyricsPanel(track.mediaId, hidden, { tick++ }, actions)
                    else QueueScreen(onClose = { page = Page.Art }, contentBottomInset = 0.dp,
                        controlsClearance = 0.dp, showHeader = false, modifier = Modifier.fillMaxSize())
                }
            }
            androidx.compose.animation.AnimatedVisibility(!hidden, Modifier.align(if (wide) Alignment.BottomEnd else Alignment.BottomCenter)) {
                Column(Modifier.width(controlsWidth).height(controlsHeight),
                    verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                    key(track.mediaId) { PlayerScrubber(track.mediaId, actions) }
                    TransportRow(compact, visible)
                    if (controlsHeight > 180.dp) VolumeRow(visible)
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                        Glyph(R.drawable.lyrics, "Lyrics", 26.dp, 48.dp, disc = lyrics) {
                            page = if (lyrics) Page.Art else Page.Lyrics
                        }
                        Box(Modifier.clip(CircleShape).glassRim(CircleShape)) {
                            if (visible && android.os.Build.VERSION.SDK_INT >= 31)
                                FrostedChromeGlass(glass, false, null, Modifier.matchParentSize(), fallbackBlur = false)
                            Row(Modifier.background(Color.White.copy(.15f)), verticalAlignment = Alignment.CenterVertically) {
                                if (page == Page.Queue) {
                                    Glyph(if (transport.shuffleModeEnabled) R.drawable.shuffle_on else R.drawable.shuffle,
                                        "Shuffle", 23.dp, 48.dp, disc = transport.shuffleModeEnabled) { connection.toggleShuffle() }
                                    Glyph(if (transport.repeatMode == Player.REPEAT_MODE_ONE) R.drawable.repeat_one else R.drawable.repeat,
                                        "Repeat", 23.dp, 48.dp, disc = transport.repeatMode != Player.REPEAT_MODE_OFF) { connection.toggleRepeat() }
                                } else {
                                    Glyph(R.drawable.bc_ic_output_speaker, "Audio output", 23.dp, 48.dp) { actions.onOpenSheet?.invoke(SheetKind.Output) }
                                    Box(Modifier.size(1.dp, 18.dp).background(Color.White.copy(.3f)))
                                    Glyph(if (lyrics) R.drawable.more_horiz else R.drawable.speaker_apple,
                                        if (lyrics) "Lyrics providers" else "Devices", 22.dp, 48.dp) {
                                        actions.onOpenSheet?.invoke(if (lyrics) SheetKind.LyricsProvider else SheetKind.Devices)
                                    }
                                }
                            }
                        }
                        Glyph(R.drawable.apple_queue, "Queue", 26.dp, 48.dp, disc = page == Page.Queue) {
                            page = if (page == Page.Queue) Page.Art else Page.Queue
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Glyph(icon: Int, label: String, size: Dp, touch: Dp, enabled: Boolean = true,
                  disc: Boolean = false, heightScale: Float = 1f, click: () -> Unit) {
    Box(Modifier.size(touch).clip(CircleShape).clickable(enabled = enabled, role = Role.Button, onClick = click),
        Alignment.Center) {
        if (disc) Box(Modifier.size(minOf(35.dp, touch)).additiveChrome(true).background(Color.White.copy(.18f), CircleShape))
        Icon(painterResource(icon), label, Modifier.size(size).scale(1f, heightScale),
            tint = Color.White.copy(if (enabled) 1f else .35f))
    }
}

@Composable
private fun TransportRow(compact: Boolean, visible: Boolean) {
    val connection = LocalPlayerConnection.current ?: return
    val state by connection.uiState.transportState.collectAsState()
    val playTouch = if (compact) 76.dp else 92.dp
    val skipSize = if (compact) 44.dp else 53.dp
    val reduced = android.os.Build.VERSION.SDK_INT >= 26 && !android.animation.ValueAnimator.areAnimatorsEnabled()
    val motion = rememberExpandedPlayPauseMotion(state.isPlaying, visible, reduced)
    val interaction = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceAround, Alignment.CenterVertically) {
        SkipButton(true, state.canSkipPrevious, skipSize, visible, reduced) { connection.seekToPrevious() }
        if (visible && state.playbackState == Player.STATE_BUFFERING) {
            Box(Modifier.size(playTouch), Alignment.Center) {
                CircularProgressIndicator(Modifier.size(if (compact) 30.dp else 38.dp), color = Color.White, strokeWidth = 3.dp)
            }
        } else {
            val iconSize = if (compact) 58.dp else 74.dp
            Box(Modifier.size(playTouch).expandedPlayPausePressCircle(motion, interaction, Color.White, iconSize, 60.dp)
                .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                    motion.onTap()
                    if (state.playbackState == Player.STATE_ENDED) {
                        connection.player.seekTo(0, 0)
                        connection.player.playWhenReady = true
                    } else connection.togglePlayPause()
                }, Alignment.Center) {
                ExpandedPlayPauseGlyph(motion, interaction, painterResource(R.drawable.bc_ic_player_play),
                    painterResource(R.drawable.bc_ic_player_pause), if (state.isPlaying) "Pause" else "Play",
                    Color.White, Modifier.size(iconSize))
            }
        }
        SkipButton(false, state.canSkipNext, skipSize, visible, reduced) { connection.seekToNext() }
    }
}

@Composable
private fun SkipButton(previous: Boolean, enabled: Boolean, iconSize: Dp, visible: Boolean,
                       reduced: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val motion = rememberPlayerSkipMotion(visible, reduced)
    Box(Modifier.size(53.dp).playerSkipPressCircle(motion, interaction, enabled, Color.White, iconSize, 60.dp)
        .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button) {
            motion.onTap()
            onClick()
        }, Alignment.Center) {
        PlayerSkipGlyph(motion, if (previous) "Previous" else "Next", Color.White.copy(if (enabled) 1f else .35f),
            Modifier.size(iconSize).scale(1f, .85f), previous)
    }
}

@Composable
private fun PlayerScrubber(id: String, actions: StyleActions) {
    val connection = LocalPlayerConnection.current ?: return
    val duration = rememberDurationMs()
    val position = rememberLivePosition(animated = false)
    val facts by remember(connection, id) { connection.streamFacts(id) }.collectAsState(initial = null)
    val badge = streamBadgeText(facts, true)
    var drag by remember { mutableStateOf<Float?>(null) }
    val shown = drag ?: (position.positionMs().toFloat() / duration).coerceIn(0f, 1f)
    fun seek(value: Float) { if (duration > 1) connection.seekTo((value * duration).toLong()) }
    Column {
        key(duration) {
            ThinSlider(shown, { drag = it }, Modifier.semantics {
                contentDescription = "Seek"
                progressBarRangeInfo = ProgressBarRangeInfo(shown, 0f..1f)
                setProgress { seek(it.coerceIn(0f, 1f)); duration > 1 }
            }, onValueChangeFinished = { drag?.let { seek(it) }; drag = null })
        }
        Row(Modifier.fillMaxWidth().offset(y = (-9).dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            val elapsed = (shown * duration).toLong()
            Text(makeTimeString(elapsed), color = Color.White.copy(.55f), style = MaterialTheme.typography.labelMedium)
            if (badge != null) StreamFormatBadge(badge, Modifier.clickable { actions.onOpenSheet?.invoke(SheetKind.StreamInfo) }, 16.dp)
            Text("-" + makeTimeString((duration - elapsed).coerceAtLeast(0)), color = Color.White.copy(.55f),
                style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun VolumeRow(visible: Boolean) {
    val volume = rememberMusicVolume(visible)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(R.drawable.volume_down), null, Modifier.size(20.dp), Color.White.copy(.5f))
        Spacer(Modifier.width(10.dp))
        ThinSlider(volume.shown, volume::drag, Modifier.weight(1f).semantics {
            contentDescription = "Music volume"
            progressBarRangeInfo = ProgressBarRangeInfo(volume.shown, 0f..1f)
            setProgress { volume.drag(it.coerceIn(0f, 1f)); volume.release(); true }
        }, volume::release, idleHeight = 6.dp, activeHeight = 10.dp)
        Spacer(Modifier.width(10.dp))
        Icon(painterResource(R.drawable.volume_up), null, Modifier.size(20.dp), Color.White.copy(.5f))
    }
}
internal fun Modifier.glassRim(shape: androidx.compose.ui.graphics.Shape): Modifier = border(
    width = 1.dp,
    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
        0f to Color.White.copy(alpha = 0.42f),
        1f to Color.White.copy(alpha = 0.14f),
    ),
    shape = shape,
)
