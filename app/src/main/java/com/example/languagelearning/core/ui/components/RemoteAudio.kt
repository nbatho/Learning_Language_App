package com.example.languagelearning.core.ui.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.example.languagelearning.BuildConfig
import java.net.URI

/** Media URLs may be relative to the API host; only http(s) without credentials is played. */
fun resolveMediaUrl(value: String): String? = runCatching {
    val uri = URI(BuildConfig.API_BASE_URL).resolve(value.trim())
    require(uri.scheme in listOf("http", "https") && uri.userInfo == null)
    uri.toString()
}.getOrNull()

/** Streams one clip at a time and releases the player with the screen. [onError] reports a failed clip. */
@Composable
fun rememberRemoteAudio(onError: () -> Unit): (String) -> Unit {
    val holder = remember { arrayOfNulls<MediaPlayer>(1) }
    DisposableEffect(Unit) { onDispose { holder[0]?.release(); holder[0] = null } }
    return remember(onError) {
        { value: String ->
            holder[0]?.release(); holder[0] = null
            val url = resolveMediaUrl(value)
            if (url == null) onError() else runCatching {
                holder[0] = MediaPlayer().apply {
                    setAudioAttributes(AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA).build())
                    setDataSource(url)
                    setOnPreparedListener { it.start() }
                    setOnErrorListener { _, _, _ -> onError(); true }
                    prepareAsync()
                }
            }.onFailure { onError() }
        }
    }
}
