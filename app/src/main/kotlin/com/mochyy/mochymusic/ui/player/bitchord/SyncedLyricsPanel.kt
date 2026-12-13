// Mochy lyric data adapter for the upstream BitChord renderer. GPL-3.0.
package com.mochyy.mochymusic.ui.player.bitchord

import androidx.compose.runtime.*
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.db.entities.LyricsEntity.Companion.LYRICS_NOT_FOUND
import com.mochyy.mochymusic.lyrics.LyricsEntry
import com.mochyy.mochymusic.lyrics.LyricsUtils
import com.mochyy.mochymusic.ui.player.LyricsReadings
import com.mochyy.mochymusic.viewmodels.LyricsScreenViewModel
import com.music.bitchord.data.lyrics.*
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

// BitChord groups answering vocals under the lead. Preserve their own timestamps.
internal fun adaptLines(lines: List<LyricsEntry>): List<LyricLine> {
    val first = lines.firstOrNull { !it.isBackground }?.agent
    val result = mutableListOf<LyricLine>()
    for (line in lines.sortedBy { it.time }) {
        val entry = line.toBitChordLine().copy(alignment =
            if (line.agent != null && line.agent != first) LyricAlignment.End else LyricAlignment.Start)
        val prev = result.lastOrNull()
        if (line.isBackground && prev != null && !prev.isGap && prev.background == null)
            result[result.lastIndex] = prev.copy(background = entry)
        else result.add(entry)
    }
    return result
}

internal data class Captions(val lines: List<LyricLine>?, val source: LyricsSource?, val missing: Boolean)

@Composable
internal fun rememberCaptions(id: String, host: MochyHost): Captions {
    val connection = LocalPlayerConnection.current ?: return Captions(null, null, true)
    val metadata by connection.mediaMetadata.collectAsState()
    val loader: LyricsScreenViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel()
    LaunchedEffect(metadata?.id) { metadata?.let(loader::ensureLyricsLoaded) }
    val entity by connection.currentLyrics.collectAsState(initial = null)
    val row = entity?.takeIf { it.id == id }
    val raw = row?.lyrics
    val parsed by produceState<Pair<List<LyricsEntry>, List<LyricLine>>?>(null, raw) {
        value = null
        if (!raw.isNullOrBlank() && raw != LYRICS_NOT_FOUND) {
            value = withContext(Dispatchers.Default) {
                runCatching { LyricsUtils.parseLyricsCached(raw).ifEmpty { LyricsUtils.parsePlainLyrics(raw) } }
                    .getOrDefault(emptyList()).let { it to adaptLines(it) }
            }
        }
    }
    val entries = parsed?.first
    val lines = entries.orEmpty()
    if (lines.isNotEmpty()) LyricsReadings(lines, id, LocalDatabase.current, row)
    LaunchedEffect(id, lines) {
        host.translations = emptyList()
        host.readings = emptyList()
        if (lines.isEmpty()) return@LaunchedEffect
        combine(lines.map { line ->
            combine(line.translatedTextFlow, line.romanizedTextFlow) { a, b -> a to b }
        }) { it.toList() }.flowOn(Dispatchers.Default).collect { result ->
            fun mapped(values: List<String?>): List<LyricLine> =
                if (values.all { it.isNullOrBlank() }) emptyList() else lines.mapIndexed { index, line ->
                    LyricLine(line.time, values[index] ?: line.text)
                }
            host.translations = mapped(result.map { it.first })
            host.readings = mapped(result.map { it.second })
        }
    }
    return remember(entries, row?.provider, raw) {
        val provider = LyricsSource.entries.find { it.label.equals(row?.provider, true) || it.name.equals(row?.provider, true) }
        Captions(parsed?.second, provider, raw == LYRICS_NOT_FOUND || raw?.isBlank() == true || entries?.isEmpty() == true)
    }
}
