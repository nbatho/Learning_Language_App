package com.example.languagelearning.feature.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Binds [tracker] to the host lifecycle (ON_START/ON_STOP = foreground/background) and to the
 * [activity] on screen. Moving between screens of the same activity keeps one session; a different
 * activity, or none, closes it.
 */
@Composable
fun TrackStudySession(tracker: StudySessionTracker, activity: StudyActivity?) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(tracker, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> tracker.foreground()
                Lifecycle.Event.ON_STOP -> tracker.background()
                else -> Unit
            }
        }
        // Delivers ON_START at once when the host is already started.
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            tracker.background()
        }
    }
    DisposableEffect(tracker, activity) {
        activity?.let(tracker::enter)
        onDispose { if (activity != null) tracker.leave() }
    }
}
