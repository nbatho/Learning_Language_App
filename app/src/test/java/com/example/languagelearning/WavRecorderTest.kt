package com.example.languagelearning

import com.example.languagelearning.core.audio.*
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class WavRecorderTest {
    private val dir: File = Files.createTempDirectory("wav-test").toFile()
    @After fun cleanUp() { dir.deleteRecursively() }

    /** Feeds a constant tone; [onRead] runs before each read so a test can stop or interrupt mid-take. */
    private class FakeSource(private val sample: Short = 1000, private val failAt: Int = -1, val onRead: (Int) -> Unit = {}) : PcmSource {
        var reads = 0; var started = false; var stopped = false; var released = false
        override fun start() { started = true }
        override fun read(buffer: ByteArray): Int {
            onRead(reads)
            if (reads++ == failAt) return -3
            val view = ByteBuffer.wrap(buffer).order(ByteOrder.LITTLE_ENDIAN)
            while (view.remaining() >= 2) view.putShort(sample)
            return buffer.size
        }
        override fun stop() { stopped = true }
        override fun release() { released = true }
    }

    private fun recorder(source: () -> PcmSource) = WavRecorder(source, Dispatchers.Unconfined)
    private fun le(bytes: ByteArray, at: Int, size: Int) = ByteBuffer.wrap(bytes, at, size).order(ByteOrder.LITTLE_ENDIAN)

    @Test fun headerIsTheCanonical44BytePcmHeader() {
        val header = WavFormat.header(32_000)
        assertEquals(44, header.size)
        assertEquals("RIFF", String(header, 0, 4))
        assertEquals(36 + 32_000, le(header, 4, 4).int)
        assertEquals("WAVEfmt ", String(header, 8, 8))
        val fmt = le(header, 16, 20)
        assertEquals(16, fmt.int)
        assertEquals(1.toShort(), fmt.short)        // PCM
        assertEquals(1.toShort(), fmt.short)        // mono
        assertEquals(16_000, fmt.int)               // sample rate
        assertEquals(32_000, fmt.int)               // byte rate
        assertEquals(2.toShort(), fmt.short)        // block align
        assertEquals(16.toShort(), fmt.short)       // bits per sample
        assertEquals("data", String(header, 36, 4))
        assertEquals(32_000, le(header, 40, 4).int)
        assertEquals(1000, WavFormat.durationMs(32_000))
    }

    @Test fun stoppingKeepsAFinalisedClipAndReleasesTheMicrophone() = runBlocking {
        lateinit var rec: WavRecorder
        val source = FakeSource(onRead = { if (it == 20) rec.stop() })
        rec = recorder { source }
        val target = File(dir, "take.wav")
        val result = rec.record(target, RecordingLimit.PRONUNCIATION.maxDurationMs) as RecorderState.Recorded
        // Stop arrives during the 21st read; the audio that read already captured is kept: 21 × 100 ms.
        assertEquals(2_100, result.clip.durationMs)
        assertFalse(result.reachedLimit)
        assertEquals(44L + 67_200, target.length())
        assertEquals(result.clip.sizeBytes, target.length())
        assertEquals("audio/wav", result.clip.contentType)
        val bytes = target.readBytes()
        assertEquals("Header được ghi lại với kích thước thật", 67_200, le(bytes, 40, 4).int)
        assertEquals(36 + 67_200, le(bytes, 4, 4).int)
        assertEquals(1000.toShort(), le(bytes, 44, 2).short)
        assertFalse(File(dir, "take.wav.part").exists())
        assertTrue(source.started && source.stopped && source.released)
        assertEquals(result, rec.state.value)
    }

    @Test fun pronunciationStopsExactlyAt30Seconds() = runBlocking {
        val target = File(dir, "long.wav")
        val result = recorder { FakeSource() }.record(target, RecordingLimit.PRONUNCIATION.maxDurationMs) as RecorderState.Recorded
        assertTrue(result.reachedLimit)
        assertEquals(30_000, result.clip.durationMs)
        assertEquals(44L + 30 * 32_000, target.length())
    }

    @Test fun assessmentAllowsFiveMinutesWithinTheBackendSizeLimit() = runBlocking {
        val result = recorder { FakeSource() }.record(File(dir, "answer.wav"), RecordingLimit.ASSESSMENT.maxDurationMs) as RecorderState.Recorded
        assertEquals(300_000, result.clip.durationMs)
        assertTrue("≤ 10 MiB của POST /pronunciation/media", result.clip.sizeBytes <= 10 * 1024 * 1024)
    }

    @Test fun anInterruptedTakeLeavesNoFile() = runBlocking {
        lateinit var rec: WavRecorder
        val source = FakeSource(onRead = { if (it == 15) rec.interrupt(InterruptReason.AUDIO_FOCUS) })
        rec = recorder { source }
        val target = File(dir, "call.wav").apply { writeText("previous take") }
        assertEquals(RecorderState.Interrupted(InterruptReason.AUDIO_FOCUS), rec.record(target, 30_000))
        assertFalse(File(dir, "call.wav.part").exists())
        assertEquals("Bản ghi cũ không bị ghi đè khi lượt mới bị gián đoạn", "previous take", target.readText())
        assertTrue(source.released)
    }

    @Test fun tooShortAndMicrophoneErrorsFailWithoutAFile() = runBlocking {
        lateinit var rec: WavRecorder
        rec = recorder { FakeSource(onRead = { if (it == 3) rec.stop() }) }
        assertEquals(RecorderState.Failed(WavRecorder.TOO_SHORT), rec.record(File(dir, "short.wav"), 30_000))
        val broken = recorder { FakeSource(failAt = 5) }.record(File(dir, "broken.wav"), 30_000)
        assertTrue(broken is RecorderState.Failed)
        val unavailable = recorder { throw IllegalStateException("Micro đang được ứng dụng khác dùng.") }.record(File(dir, "busy.wav"), 30_000)
        assertEquals(RecorderState.Failed("Micro đang được ứng dụng khác dùng."), unavailable)
        assertEquals(emptyList<String>(), dir.list()!!.toList())
    }

    @Test fun discardDeletesTheKeptClip() = runBlocking {
        lateinit var rec: WavRecorder
        rec = recorder { FakeSource(onRead = { if (it == 10) rec.stop() }) }
        val target = File(dir, "again.wav")
        rec.record(target, 30_000)
        assertTrue(target.exists())
        rec.discard()
        assertFalse(target.exists())
        assertEquals(RecorderState.Idle, rec.state.value)
    }
}
