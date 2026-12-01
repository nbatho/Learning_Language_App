package com.example.languagelearning

import com.example.languagelearning.core.audio.PcmSource
import com.example.languagelearning.core.audio.RecorderState
import com.example.languagelearning.core.audio.RecordingLimit
import com.example.languagelearning.core.audio.WavFormat
import com.example.languagelearning.core.audio.WavRecorder
import com.example.languagelearning.feature.practice.screens.deleteSavedRecording
import com.example.languagelearning.feature.practice.screens.formatAudioClock
import com.example.languagelearning.feature.practice.screens.selfPracticeRecordingName
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelfPracticeSpeakingRecorderTest {
    private class FakePcmSource(private val totalBytes: Int) : PcmSource {
        private var sent = 0
        override fun start() = Unit
        override fun read(buffer: ByteArray): Int {
            if (sent >= totalBytes) return 0
            val count = minOf(buffer.size, totalBytes - sent)
            buffer.fill(1, 0, count)
            sent += count
            return count
        }
        override fun stop() = Unit
        override fun release() = Unit
    }

    @Test
    fun wavDurationFromFileAndHelpersWorkCleanly() {
        val dir = Files.createTempDirectory("self-practice-wav").toFile()
        try {
            val missing = File(dir, "missing.wav")
            assertEquals(0L, WavFormat.durationMsFromFile(missing))
            assertTrue(deleteSavedRecording(missing))

            val oneSecFile = File(dir, "one-sec.wav")
            val dataBytes = WavFormat.dataBytesFor(1_500L)
            oneSecFile.outputStream().use { out ->
                out.write(WavFormat.header(dataBytes))
                out.write(ByteArray(dataBytes.toInt()))
            }
            assertEquals(1_500L, WavFormat.durationMsFromFile(oneSecFile))
            assertTrue(deleteSavedRecording(oneSecFile))
            assertFalse(oneSecFile.exists())

            assertEquals("00:00", formatAudioClock(0L))
            assertEquals("01:05", formatAudioClock(65_000L))
            assertEquals("03:00", formatAudioClock(RecordingLimit.SELF_PRACTICE.maxDurationMs))
            assertTrue(selfPracticeRecordingName("prompt:123/abc-4").matches(Regex("[A-Za-z0-9_-]+")))
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun resetToIdleKeepsSavedSelfPracticeFileSafeFromLaterDiscard() = runTest {
        val dir = Files.createTempDirectory("self-practice-recorder").toFile()
        try {
            val target = File(dir, "self-practice-p1.wav")
            val bytes = WavFormat.dataBytesFor(1_000L).toInt()
            val recorder = WavRecorder({ FakePcmSource(bytes) }, io = Dispatchers.Unconfined)
            val result = recorder.record(target, limitMs = 1_000L)
            assertTrue(result is RecorderState.Recorded)
            assertTrue(target.isFile)
            assertEquals(1_000L, WavFormat.durationMsFromFile(target))

            // Self-practice resets shared recorder to Idle while keeping the local WAV file intact.
            recorder.resetToIdle()
            assertEquals(RecorderState.Idle, recorder.state.value)
            // A later discard() from another screen (e.g. Pronunciation) must not delete our saved clip.
            recorder.discard()
            assertTrue(target.isFile)
        } finally {
            dir.deleteRecursively()
        }
    }
}
