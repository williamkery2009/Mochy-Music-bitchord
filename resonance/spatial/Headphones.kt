package com.music.bitchord.playback.audio

import com.music.bitchord.data.settings.AppSettings
import java.nio.ByteBuffer

internal class Headphones(private val channels: Int, private val rate: Int, capacity: Int) {
    val input = AudioBlock(channels, capacity)
    private val storage = ByteBuffer.allocateDirect((1024 + capacity * (channels + 2)) * 4)
    private var reported = false

    private external fun render(input: FloatArray, output: FloatArray, frames: Int,
                                channels: Int, rate: Int, storage: ByteBuffer)

    fun process(output: AudioBlock) {
        output.reset(input.frameCount)
        render(input.samples, output.samples, input.frameCount, channels, rate, storage)
        if (!reported) {
            reported = true
            if (android.os.Build.SUPPORTED_ABIS.firstOrNull() == "x86_64") {
                println("ResonanceHRTF channels=$channels rate=$rate frames=${input.frameCount}")
            }
        }
    }

    fun flush() {
        for (i in 0 until 512) storage.putLong(i * 8, 0L)
    }

    companion object {
        private val ready by lazy {
            try { System.loadLibrary("resonance"); true } catch (_: LinkageError) { false }
        }
        fun supports(ch: Int, rate: Int): Boolean =
            (rate == 44100 || rate == 48000) &&
            (if (ch == 2) AppSettings.stereoRoom.value
             else (ch == 6 || ch == 8) && AppSettings.headphoneSurround.value) && ready
    }
}
