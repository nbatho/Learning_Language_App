package com.example.languagelearning.feature.lesson.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.RequestStatus
import com.example.languagelearning.core.ui.components.resolveMediaUrl
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_IMAGE_BYTES = 8 * 1024 * 1024
private const val MAX_IMAGE_DIMENSION = 1600

@Composable
internal fun LessonImage(mediaUrl: String, description: String?) {
    var attempt by remember(mediaUrl) { mutableIntStateOf(0) }
    val image by produceState<Result<Bitmap>?>(null, mediaUrl, attempt) {
        value = null
        value = withContext(Dispatchers.IO) { runCatching { loadImage(mediaUrl) } }
    }
    val bitmap = image?.getOrNull()
    if (bitmap != null) {
        Image(remember(bitmap) { bitmap.asImageBitmap() }, description?.takeIf { it.isNotBlank() } ?: stringResource(R.string.remote_lesson_image),
            Modifier.fillMaxWidth().heightIn(max = 360.dp))
    } else {
        RequestStatus(image == null, if (image?.isFailure == true) stringResource(R.string.remote_media_error) else null,
            stringResource(R.string.remote_retry), { attempt++ }, loadingMessage = stringResource(R.string.remote_loading_image))
    }
}

private fun loadImage(mediaUrl: String): Bitmap {
    val url = resolveMediaUrl(mediaUrl) ?: throw IOException("Invalid image URL")
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 10_000
    connection.readTimeout = 10_000
    val bytes = try {
        check(connection.contentLength <= MAX_IMAGE_BYTES)
        connection.inputStream.use { stream ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                check(output.size() + count <= MAX_IMAGE_BYTES)
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
    } finally {
        connection.disconnect()
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_IMAGE_DIMENSION) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: throw IOException("Invalid image")
}
