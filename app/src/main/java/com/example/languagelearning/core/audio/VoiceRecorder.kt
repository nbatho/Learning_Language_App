package com.example.languagelearning.core.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Where a user's recordings live: under `users/<id>/`, so clearing local data, signing out and deleting
 * the account remove them with everything else of that account.
 */
fun recordingFile(context: Context, userId: String, name: String): File {
    require(userId.matches(Regex("[A-Za-z0-9_-]+")) && name.matches(Regex("[A-Za-z0-9_-]+")))
    return File(context.filesDir, "users/$userId/recordings/$name.wav")
}

enum class StartResult { STARTED, NEEDS_PERMISSION, PERMISSION_DENIED, AUDIO_BUSY, ALREADY_RECORDING }

/**
 * Microphone permission, audio focus, lifecycle and playback around one [WavRecorder], shared by
 * pronunciation and assessment speaking. Created with [rememberVoiceRecorder].
 */
class VoiceRecorder internal constructor(
    val recorder: WavRecorder,
    val player: WavPlayer,
    private val focus: AudioFocusGuard,
    private val scope: CoroutineScope,
    private val hasPermission: () -> Boolean,
    private val askPermission: () -> Unit,
) {
    /** Set once the user refuses; send them to the settings screen (PRACTICE-13) instead of asking again. */
    var permissionDenied by mutableStateOf(false)
        internal set

    /**
     * Starts a take into [target]. Without permission it asks first and returns [StartResult.NEEDS_PERMISSION];
     * call again once granted. Refused audio focus (a call in progress) returns [StartResult.AUDIO_BUSY].
     */
    fun start(target: File, limit: RecordingLimit): StartResult {
        if (recorder.recording) return StartResult.ALREADY_RECORDING
        if (!hasPermission()) {
            if (permissionDenied) return StartResult.PERMISSION_DENIED
            askPermission(); return StartResult.NEEDS_PERMISSION
        }
        player.release()
        if (!focus.acquire()) return StartResult.AUDIO_BUSY
        scope.launch {
            try { recorder.record(target, limit.maxDurationMs) } finally { focus.release() }
        }
        return StartResult.STARTED
    }

    fun stop() = recorder.stop()

    /** Plays the kept clip back before sending; pauses if it is already playing. */
    fun togglePlayback() {
        val clip = (recorder.state.value as? RecorderState.Recorded)?.clip ?: return
        if (player.state.value.playing) player.pause() else player.play(clip.file)
    }

    /** Throws the kept clip away so the learner can record again. */
    fun discard() { player.release(); recorder.discard() }

    internal fun interrupt(reason: InterruptReason) {
        recorder.interrupt(reason)
        player.pause()
    }
}

/**
 * Remembers a [VoiceRecorder] for the current screen. Leaving the foreground or losing audio focus
 * abandons a take in progress; leaving the screen releases the microphone and the player.
 */
@SuppressLint("MissingPermission") // AudioRecordSource is only opened after hasPermission() returned true.
@Composable
fun rememberVoiceRecorder(): VoiceRecorder {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var controller: VoiceRecorder? by remember { mutableStateOf(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        controller?.permissionDenied = !granted
    }
    val voice = remember(context, scope) {
        val recorder = WavRecorder({ AudioRecordSource() })
        lateinit var created: VoiceRecorder
        created = VoiceRecorder(recorder, WavPlayer(scope),
            AudioFocusGuard(context) { created.interrupt(InterruptReason.AUDIO_FOCUS) }, scope,
            hasPermission = { ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED },
            askPermission = { launcher.launch(Manifest.permission.RECORD_AUDIO) })
        created
    }
    SideEffect { controller = voice }
    DisposableEffect(lifecycle, voice) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) voice.interrupt(InterruptReason.BACKGROUND)
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            voice.recorder.interrupt(InterruptReason.BACKGROUND)
            voice.player.release()
        }
    }
    return voice
}
