package com.example.languagelearning.core.audio

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The one format the backend accepts for speech (`audio/wav`): PCM, 16 kHz, mono, 16-bit little-endian,
 * behind the canonical 44-byte RIFF header.
 */
object WavFormat {
    const val CONTENT_TYPE = "audio/wav"
    const val SAMPLE_RATE = 16_000
    const val CHANNELS = 1
    const val BITS_PER_SAMPLE = 16
    const val HEADER_BYTES = 44
    const val BYTES_PER_SECOND = SAMPLE_RATE * CHANNELS * BITS_PER_SAMPLE / 8
    private const val BLOCK_ALIGN = CHANNELS * BITS_PER_SAMPLE / 8

    fun header(dataBytes: Long): ByteArray {
        require(dataBytes in 0..MAX_DATA_BYTES) { "WAV data must be 0..$MAX_DATA_BYTES bytes" }
        return ByteBuffer.allocate(HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII)); putInt((36 + dataBytes).toInt())
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII)); putInt(16)
            putShort(1) // PCM
            putShort(CHANNELS.toShort()); putInt(SAMPLE_RATE); putInt(BYTES_PER_SECOND)
            putShort(BLOCK_ALIGN.toShort()); putShort(BITS_PER_SAMPLE.toShort())
            put("data".toByteArray(Charsets.US_ASCII)); putInt(dataBytes.toInt())
        }.array()
    }

    /** Whole samples only: a trailing odd byte is not audio. */
    fun durationMs(dataBytes: Long): Long = (dataBytes / BLOCK_ALIGN) * 1000 / SAMPLE_RATE

    /** Duration of a saved canonical 44-byte WAV file on disk, or 0 if missing/truncated. */
    fun durationMsFromFile(file: File): Long {
        if (!file.isFile) return 0L
        val dataBytes = (file.length() - HEADER_BYTES).coerceAtLeast(0L)
        return durationMs(dataBytes)
    }

    fun dataBytesFor(durationMs: Long): Long = durationMs * SAMPLE_RATE / 1000 * BLOCK_ALIGN

    /** Rewrites the size fields once the length is known; the file must start with a [header]. */
    fun finalize(file: File, dataBytes: Long) {
        RandomAccessFile(file, "rw").use { it.seek(0); it.write(header(dataBytes)) }
    }

    private const val MAX_DATA_BYTES = Int.MAX_VALUE.toLong() - 36
}

/** A finished recording on the device, ready for playback or upload. */
data class WavClip(val file: File, val durationMs: Long, val sizeBytes: Long) {
    val contentType: String get() = WavFormat.CONTENT_TYPE
}

/** Upper bounds per recording purpose. */
enum class RecordingLimit(val maxDurationMs: Long) {
    PRONUNCIATION(30_000),
    /** Local self-practice speaking recording kept on device. */
    SELF_PRACTICE(180_000),
    /** Speaking answers of an assessment. */
    ASSESSMENT(300_000),
}
