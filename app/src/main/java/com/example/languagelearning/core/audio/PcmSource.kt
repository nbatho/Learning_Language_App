package com.example.languagelearning.core.audio

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission

/** Raw 16 kHz mono 16-bit PCM; [read] blocks and returns the bytes read, or a negative error code. */
interface PcmSource {
    fun start()
    fun read(buffer: ByteArray): Int
    fun stop()
    fun release()
}

/** Microphone input through [AudioRecord]; requires RECORD_AUDIO to have been granted. */
class AudioRecordSource @RequiresPermission(Manifest.permission.RECORD_AUDIO) constructor() : PcmSource {
    private val record: AudioRecord = run {
        val minimum = AudioRecord.getMinBufferSize(WavFormat.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minimum <= 0) throw IllegalStateException("Thiết bị không hỗ trợ ghi âm 16 kHz.")
        val input = try {
            AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, WavFormat.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT, maxOf(minimum, WavFormat.BYTES_PER_SECOND / 5))
        } catch (error: SecurityException) {
            throw IllegalStateException("Ứng dụng chưa được cấp quyền dùng micro.", error)
        }
        if (input.state != AudioRecord.STATE_INITIALIZED) {
            input.release()
            throw IllegalStateException("Không mở được micro.")
        }
        input
    }

    override fun start() {
        record.startRecording()
        // Another app holding the microphone leaves the recorder stopped without throwing.
        if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) throw IllegalStateException("Micro đang được ứng dụng khác dùng.")
    }
    override fun read(buffer: ByteArray): Int = record.read(buffer, 0, buffer.size)
    override fun stop() { if (record.recordingState == AudioRecord.RECORDSTATE_RECORDING) record.stop() }
    override fun release() = record.release()
}
