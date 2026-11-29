package com.example.languagelearning.core.audio

import android.media.MediaPlayer
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(val playing: Boolean = false, val positionMs: Long = 0, val durationMs: Long = 0)

/** Plays a recorded clip back before it is sent. One clip at a time; [release] when the screen goes. */
class WavPlayer(private val scope: CoroutineScope) {
    private val mutableState = MutableStateFlow(PlaybackState())
    val state = mutableState.asStateFlow()
    private var player: MediaPlayer? = null
    private var ticker: Job? = null

    fun play(file: File) {
        release()
        player = MediaPlayer().apply {
            setDataSource(file.path)
            setOnCompletionListener { stopTicker(); mutableState.value = mutableState.value.copy(playing = false, positionMs = 0) }
            prepare()
            start()
        }
        mutableState.value = PlaybackState(true, 0, player?.duration?.toLong() ?: 0)
        ticker = scope.launch {
            while (isActive) {
                player?.let { mutableState.value = mutableState.value.copy(positionMs = it.currentPosition.toLong()) }
                delay(200)
            }
        }
    }

    /** Streams a reference recording (e.g. sampleAudioUrl) without blocking the main thread. */
    fun playUrl(url: String, onStarted: () -> Unit = {}, onError: () -> Unit = {}) {
        release()
        val remote = MediaPlayer()
        player = remote
        fun fail() { if (player === remote) { release(); onError() } }
        runCatching {
            remote.setDataSource(url)
            remote.setOnPreparedListener {
                if (player === it) runCatching {
                    it.start()
                    mutableState.value = PlaybackState(true, 0, it.duration.toLong())
                    onStarted()
                }.onFailure { fail() }
            }
            remote.setOnCompletionListener {
                if (player === it) mutableState.value = mutableState.value.copy(playing = false, positionMs = 0)
            }
            remote.setOnErrorListener { _, _, _ -> fail(); true }
            remote.prepareAsync()
        }.onFailure { fail() }
    }

    fun pause() {
        player?.takeIf { it.isPlaying }?.pause()
        stopTicker()
        mutableState.value = mutableState.value.copy(playing = false)
    }

    fun release() {
        stopTicker()
        player?.release()
        player = null
        mutableState.value = PlaybackState()
    }

    private fun stopTicker() { ticker?.cancel(); ticker = null }
}
