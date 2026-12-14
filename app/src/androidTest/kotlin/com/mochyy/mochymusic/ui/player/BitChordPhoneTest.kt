package com.mochyy.mochymusic.ui.player

import androidx.datastore.preferences.core.edit
import com.mochyy.mochymusic.utils.dataStore
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import android.content.Intent
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mochyy.mochymusic.LocalDatabase
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.MainActivity
import com.mochyy.mochymusic.db.entities.LyricsEntity
import com.mochyy.mochymusic.extensions.toMediaItem
import com.mochyy.mochymusic.link.LinkPlayer
import com.mochyy.mochymusic.models.MediaMetadata
import com.mochyy.mochymusic.ui.player.bitchord.NowPlayingScreen
import com.mochyy.mochymusic.ui.player.styles.StyleActions
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Test
import org.junit.runner.RunWith

// Instrumentation fixture for a disposable emulator only. No user account or network is needed.
@RunWith(AndroidJUnit4::class)
class BitChordPhoneTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun screenshot(name: String) {
        val pixels = checkNotNull(instrumentation.uiAutomation.takeScreenshot())
        File(context.getExternalFilesDir(null), "bc-$name.png").outputStream().use {
            check(pixels.compress(Bitmap.CompressFormat.PNG, 100, it))
        }
        pixels.recycle()
    }

    private fun find(node: AccessibilityNodeInfo?, label: String): AccessibilityNodeInfo? {
        node ?: return null
        if (node.contentDescription?.toString().equals(label, true)) return node
        for (index in 0 until node.childCount) find(node.getChild(index), label)?.let { return it }
        return null
    }

    private fun press(label: String) {
        repeat(20) {
            var node = find(instrumentation.uiAutomation.rootInActiveWindow, label)
            while (node != null) {
                if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                node = node.parent
            }
            Thread.sleep(350)
        }
        error("Could not press $label")
    }

    private fun awaitMain(description: String, condition: () -> Boolean) {
        repeat(80) {
            var satisfied = false
            instrumentation.runOnMainSync { satisfied = condition() }
            if (satisfied) return
            Thread.sleep(100)
        }
        error("Timed out waiting for $description")
    }

    @Test fun playerAndQueue() {
        check(android.os.Build.MODEL.contains("sdk", ignoreCase = true) ||
            android.os.Build.HARDWARE in listOf("ranchu", "goldfish"))
        File(context.noBackupFilesDir, "setup_wizard_completed").createNewFile()
        kotlinx.coroutines.runBlocking {
            context.dataStore.edit {
                it[com.mochyy.mochymusic.constants.SetupCompletedKey] = true
                it[com.mochyy.mochymusic.constants.ModulePackPromptedKey] = true
            }
        }
        val art = File(context.cacheDir, "sunset.png")
        val image = Bitmap.createBitmap(720, 720, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(image)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG)
        ink.shader = LinearGradient(0f, 0f, 120f, 720f,
            intArrayOf(0xff26395c.toInt(), 0xffae5285.toInt(), 0xffffb850.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawPaint(ink)
        ink.shader = null
        ink.color = Color.rgb(255, 236, 184)
        canvas.drawCircle(372f, 417f, 147f, ink)
        ink.color = Color.rgb(51, 33, 78)
        canvas.drawCircle(245f, 1400f, 850f, ink)
        art.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()
        val audio = File(context.cacheDir, "silence.wav")
        val bytes = 16000 * 90
        val wave = ByteBuffer.allocate(44 + bytes).order(ByteOrder.LITTLE_ENDIAN)
        wave.put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray())
            .putInt(16).putShort(1).putShort(1).putInt(8000).putInt(16000).putShort(2)
            .putShort(16).put("data".toByteArray()).putInt(bytes)
        audio.writeBytes(wave.array())
        val tracks = listOf("Afterglow", "Falling Light", "Night Signal").mapIndexed { index, title ->
            MediaMetadata("local:bc-fixture-$index", title, listOf(MediaMetadata.Artist(null,"Studio Test")),
                90, thumbnailUrl = art.toURI().toString(), localUri = audio.toURI().toString())
        }
        // The host draws continuously. Do not block on ActivityScenario's UI idle barrier.
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        var screen: MainActivity? = null
        try {
            for (attempt in 0 until 100) {
                instrumentation.runOnMainSync {
                    screen = ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(Stage.RESUMED).filterIsInstance<MainActivity>().firstOrNull()
                }
                if (screen != null && LinkPlayer.connection != null) break
                Thread.sleep(200)
            }
            val activity = checkNotNull(screen)
            android.util.Log.w("BitChordTest", "Activity resumed")
            val connection = checkNotNull(LinkPlayer.connection)
            connection.database.query {
                for (track in tracks) upsert(LyricsEntity(track.id,
                    "[00:00.00]The evening turns to gold\n[00:08.00]Light over the water\n[00:15.00]The skyline fades away\n[00:23.00]One more night\n[00:28.00]One more song", "LRCLIB"))
            }
            val preview = androidx.compose.runtime.mutableStateOf(true)
            instrumentation.runOnMainSync {
                android.util.Log.w("BitChordTest", "Starting player")
                connection.player.setMediaItems(tracks.map { it.toMediaItem() })
                connection.player.prepare()
                connection.player.play()
                activity.setContentView(android.widget.FrameLayout(activity))
                activity.setContent {
                    CompositionLocalProvider(LocalPlayerConnection provides connection,
                        LocalDatabase provides connection.database) {
                        NowPlayingScreen(StyleActions({}, {}), Modifier.fillMaxSize(), preview.value)
                    }
                }
            }
            Thread.sleep(1800)
            instrumentation.runOnMainSync {
                android.util.Log.w("BitChordTest", "Selecting BitChord")
                preview.value = false
            }
            Thread.sleep(6000)
            screenshot("player")
            instrumentation.uiAutomation.executeShellCommand("dumpsys gfxinfo ${context.packageName} reset").let {
                android.os.ParcelFileDescriptor.AutoCloseInputStream(it).use { stream -> stream.readBytes() }
            }
            press("Pause")
            awaitMain("pause intent") { !connection.uiState.transportState.value.isPlaying }
            awaitMain("end of Mochy pause fade") { !connection.player.playWhenReady }
            Thread.sleep(500)
            screenshot("paused")
            instrumentation.runOnMainSync { connection.player.seekTo(2500L) }
            awaitMain("seek while paused") { connection.player.currentPosition in 2400L..2600L }
            press("Play")
            awaitMain("resume") { connection.player.isPlaying }
            press("Lyrics")
            Thread.sleep(2200)
            screenshot("lyrics")
            Thread.sleep(4800)
            screenshot("immersive")
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            Thread.sleep(1800)
            press("Up next")
            Thread.sleep(2200)
            screenshot("queue")
            instrumentation.runOnMainSync { connection.player.seekToNextMediaItem() }
            Thread.sleep(1800)
            instrumentation.runOnMainSync {
                check(connection.player.currentMediaItemIndex == 1)
                connection.player.pause()
                preview.value = true
            }
            Thread.sleep(800)
            instrumentation.runOnMainSync { preview.value = false }
            Thread.sleep(1600)
            instrumentation.runOnMainSync { check(!activity.isFinishing) }
            instrumentation.uiAutomation.executeShellCommand("dumpsys gfxinfo ${context.packageName} framestats").let {
                android.os.ParcelFileDescriptor.AutoCloseInputStream(it).use { stream ->
                    File(context.getExternalFilesDir(null), "bc-frames.txt").outputStream().use { out -> stream.copyTo(out) }
                }
            }
        } finally {
            instrumentation.runOnMainSync { screen?.finish() }
        }
    }
}
