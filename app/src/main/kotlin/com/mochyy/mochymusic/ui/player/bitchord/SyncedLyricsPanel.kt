// Adapted 2026-12-13 from BitChord PlayerLyrics / SyncedLyricsPanel (GPL-3.0).
// Mochy timestamps are milliseconds for lines, seconds for individual words.
package com.mochyy.mochymusic.ui.player.bitchord

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.db.entities.LyricsEntity.Companion.LYRICS_NOT_FOUND
import com.mochyy.mochymusic.lyrics.*
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.player.LyricsReadings
import com.mochyy.mochymusic.ui.player.styles.*
import com.mochyy.mochymusic.viewmodels.LyricsScreenViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs

private val LINE_FALLOFF_BLUR = arrayOf(0.dp, 1.dp, 1.dp, 1.7.dp, 2.4.dp)
private val LINE_FALLOFF_ALPHA_PHONE = floatArrayOf(1f, 0.74f, 0.6f, 0.48f, 0.4f, 0.34f)
private const val INACTIVE_SCALE = 0.98f

internal fun activeIndex(times: LongArray, now: Long): Int {
    var low = 0
    var high = times.size
    while (low < high) {
        val mid = (low + high) ushr 1
        if (times[mid] <= now) low = mid + 1 else high = mid
    }
    return low - 1
}

@Composable
internal fun SyncedLyricsPanel(trackKey: String, hidden: Boolean, reveal: () -> Unit, actions: StyleActions) {
    val connection = LocalPlayerConnection.current ?: return
    val metadata by connection.mediaMetadata.collectAsState()
    val loader: LyricsScreenViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
    LaunchedEffect(metadata?.id) { metadata?.let(loader::ensureLyricsLoaded) }
    val entity by connection.currentLyrics.collectAsState(initial = null)
    val raw = entity?.takeIf { it.id == trackKey }?.lyrics
    val all = remember(raw) {
        if (raw.isNullOrBlank() || raw == LYRICS_NOT_FOUND) emptyList()
        else runCatching { LyricsUtils.parseLyricsCached(raw).ifEmpty { LyricsUtils.parsePlainLyrics(raw) } }
            .getOrDefault(emptyList())
    }
    if (all.isEmpty()) {
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            Text(if (raw == null) "Looking for lyrics…  ·  Choose source" else "No lyrics  ·  Choose source",
                Modifier.clickable { actions.onOpenSheet?.invoke(SheetKind.LyricsProvider) }.padding(14.dp), Color.White)
        }
        return
    }
    LyricsReadings(all, trackKey, LocalDatabase.current, entity)
    val lines = remember(all) { all.filter { it.text.isNotBlank() }.sortedBy { it.time } }
    val timed = remember(lines) { !LyricsUtils.isUnsynced(lines) && lines.any { it.time > 0 || !it.words.isNullOrEmpty() } }
    val times = remember(lines) { LongArray(lines.size) { lines[it].time } }
    val clock = rememberLivePosition().withLyricsOffset()
    val focus by remember(times, clock) { derivedStateOf { if (timed) activeIndex(times, clock.positionMs()) else -1 } }
    key(trackKey) {
        val state = rememberLazyListState()
        val dragging by state.interactionSource.collectIsDraggedAsState()
        var browsing by remember { mutableStateOf(false) }
        LaunchedEffect(dragging) {
            if (dragging) browsing = true
            else if (browsing) { delay(3500); browsing = false }
        }
        LaunchedEffect(focus, browsing) {
            if (!browsing && focus >= 0) state.animateScrollToItem(focus)
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            LazyColumn(Modifier.fillMaxSize().revealLyricsControlsOnTap(hidden, reveal), state = state,
                contentPadding = PaddingValues(top = maxHeight * .15f, bottom = maxHeight * .65f)) {
                itemsIndexed(lines) { index, line ->
                    val active = focus >= 0 && line.time == times[focus]
                    val distance = if (browsing || !timed || active) 0 else abs(index - focus.coerceAtLeast(0))
                    val scale = animateFloatAsState(if (active) 1f else INACTIVE_SCALE, label = "sing")
                    val translation by line.translatedTextFlow.collectAsState()
                    val reading by line.romanizedTextFlow.collectAsState()
                    val other = line.agent != null && line.agent != lines.firstOrNull { !it.isBackground }?.agent
                    Column(Modifier.fillMaxWidth().clickable(enabled = timed, onClickLabel = "Seek to lyric") {
                        connection.seekTo((line.time - connection.lyricsOffsetMs.value).coerceAtLeast(0))
                        browsing = false
                        reveal()
                    }.padding(vertical = if (line.isBackground) 4.dp else 11.dp)
                        .graphicsLayer {
                            alpha = LINE_FALLOFF_ALPHA_PHONE[distance.coerceAtMost(5)]
                            scaleX = scale.value
                            scaleY = scale.value
                            transformOrigin = TransformOrigin(if (other) 1f else 0f, .5f)
                        }.blur(LINE_FALLOFF_BLUR[distance.coerceAtMost(4)]),
                        horizontalAlignment = if (other) Alignment.End else Alignment.Start) {
                        SungLine(line, clock, active)
                        for (extra in listOfNotNull(reading, translation).distinct()) {
                            if (extra.isNotBlank() && extra != line.text)
                                Text(extra, color = Color.White.copy(.75f), fontSize = 20.sp, lineHeight = 25.sp)
                        }
                    }
                }
            }
        }
    }
}

// Keep the renderer on whole lines when a provider has no usable word alignment.
internal fun LyricsEntry.toBitChordLine(): LyricLine {
    val source = syllables?.takeIf { it.isNotEmpty() } ?: words.orEmpty()
    var cursor = 0
    var lastStart = Long.MIN_VALUE
    val aligned = mutableListOf<LyricWord>()
    for (word in source) {
        val token = word.text.trim()
        if (token.isEmpty()) continue
        val index = text.indexOf(token, cursor, ignoreCase = true)
        val start = (1000 * word.startTime).toLong()
        val end = (1000 * word.endTime).toLong()
        if (index < 0 || !word.startTime.isFinite() || !word.endTime.isFinite() ||
            start < lastStart || end <= start) return LyricLine(time, text)
        cursor = index + token.length
        lastStart = start
        aligned.add(LyricWord(start, end, text.substring(index, cursor)))
    }
    return LyricLine(time, text, aligned)
}

@Composable
private fun SungLine(line: LyricsEntry, clock: LivePosition, active: Boolean) {
    val adapted = remember(line) { line.toBitChordLine() }
    val style = TextStyle(fontWeight = FontWeight.Bold,
        fontSize = if (line.isBackground) 23.sp else 30.sp,
        lineHeight = if (line.isBackground) 29.sp else 36.sp)
    if (adapted.isWordSynced && active) {
        SweptLyricLine(adapted, clock, style, dimAlpha = .45f, glowAlpha = .42f, feather = true)
    } else Text(line.text, color = Color.White, style = style)
}
