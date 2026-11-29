package com.eimsound.eimusic.audio

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import platform.posix.getenv
import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertTrue

class NativeAudioEngineSmokeTest {
    @OptIn(ExperimentalForeignApi::class)
    private fun env(name: String): String? = getenv(name)?.toKString()

    @Test
    fun opensAndPlaysLocalFile() = runBlocking {
        val generatedPath = "/tmp/eimusic-native-smoke.wav"
        val path = env("EIMUSIC_TEST_AUDIO") ?: generatedPath
        if (env("EIMUSIC_TEST_AUDIO") == null) writeTestWav(generatedPath)

        val engine = NativeAudioEngine(log = ::println)
        try {
            val duration = engine.openFile(path)
            println("Opened local audio: duration=${duration}ms")
            assertTrue(duration > 0, "expected a positive duration for $path")

            engine.play()
            delay(500)
            assertTrue(engine.position() > 0, "expected playback position to advance")
            engine.seek(5_000)
            delay(300)
            assertTrue(engine.position() in 5_000..5_500, "expected seek to 5000ms, got ${engine.position()}")
            engine.pause()
            engine.stop()
        } finally {
            engine.release()
            if (env("EIMUSIC_TEST_AUDIO") == null) {
                SystemFileSystem.delete(Path(generatedPath), mustExist = false)
            }
        }
    }

    private fun writeTestWav(path: String) {
        val sampleRate = 44_100
        val seconds = 10
        val dataSize = sampleRate * seconds * 2
        val bytes = ByteArray(44 + dataSize)

        fun putInt(offset: Int, value: Int) {
            bytes[offset] = (value and 0xFF).toByte()
            bytes[offset + 1] = ((value shr 8) and 0xFF).toByte()
            bytes[offset + 2] = ((value shr 16) and 0xFF).toByte()
            bytes[offset + 3] = ((value shr 24) and 0xFF).toByte()
        }
        fun putShort(offset: Int, value: Int) {
            bytes[offset] = (value and 0xFF).toByte()
            bytes[offset + 1] = ((value shr 8) and 0xFF).toByte()
        }

        bytes[0] = 'R'.code.toByte(); bytes[1] = 'I'.code.toByte()
        bytes[2] = 'F'.code.toByte(); bytes[3] = 'F'.code.toByte()
        putInt(4, 36 + dataSize)
        bytes[8] = 'W'.code.toByte(); bytes[9] = 'A'.code.toByte()
        bytes[10] = 'V'.code.toByte(); bytes[11] = 'E'.code.toByte()
        bytes[12] = 'f'.code.toByte(); bytes[13] = 'm'.code.toByte()
        bytes[14] = 't'.code.toByte(); bytes[15] = ' '.code.toByte()
        putInt(16, 16)
        putShort(20, 1)
        putShort(22, 1)
        putInt(24, sampleRate)
        putInt(28, sampleRate * 2)
        putShort(32, 2)
        putShort(34, 16)
        bytes[36] = 'd'.code.toByte(); bytes[37] = 'a'.code.toByte()
        bytes[38] = 't'.code.toByte(); bytes[39] = 'a'.code.toByte()
        putInt(40, dataSize)

        for (i in 0 until sampleRate * seconds) {
            val sample = (sin(2.0 * PI * 440.0 * i / sampleRate) * Short.MAX_VALUE * 0.2).toInt()
            putShort(44 + i * 2, sample)
        }

        SystemFileSystem.sink(Path(path)).buffered().use { it.write(bytes) }
    }

    @Test
    fun opensAndPlaysNetworkStream() = runBlocking {
        val url = env("EIMUSIC_TEST_STREAM_URL") ?: return@runBlocking
        val cachePath = "/tmp/eimusic-native-stream-smoke.flac"
        val client = HttpClient(CIO)
        val stream = NetworkStream(url, client, cachePath, ::println)
        val download = launch(Dispatchers.Default) { stream.start() }
        try {
            stream.waitForPrebuffer()
            assertTrue(stream.getBuffer().available() > 0, "expected prebuffered audio data")

            val engine = NativeAudioEngine(log = ::println)
            try {
                val duration = engine.openStream(stream.getBuffer())
                println("Opened network audio: duration=${duration}ms")
                assertTrue(duration > 0, "expected a positive duration for $url")

                engine.play()
                delay(1_500)
                engine.seek(30_000)
                delay(300)
                assertTrue(engine.position() in 30_000..31_000, "expected seek to 30000ms, got ${engine.position()}")
                engine.pause()
                engine.stop()
            } finally {
                engine.release()
            }
        } finally {
            stream.close()
            download.cancelAndJoin()
            client.close()
        }
    }
}
