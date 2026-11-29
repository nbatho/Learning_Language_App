package com.example.languagelearning.feature.lookup

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MAX_IMAGE_BYTES = 700 * 1024
private const val UPLOAD_SIDE = 2048

internal suspend fun previewOcrImage(context: Context, uri: Uri): Bitmap =
    withContext(Dispatchers.IO) { decodeImage(context, uri, 840) }

internal suspend fun encodeOcrImage(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    val bitmap = decodeImage(context, uri, UPLOAD_SIDE)
    try {
        val buffer = ByteArrayOutputStream()
        for (quality in listOf(88, 75, 62, 48, 35)) {
            buffer.reset()
            if (bitmap.compress(Bitmap.CompressFormat.JPEG, quality, buffer) && buffer.size() <= MAX_IMAGE_BYTES) {
                return@withContext Base64.encodeToString(buffer.toByteArray(), Base64.NO_WRAP)
            }
        }
        throw IOException("OCR image exceeds upload limit")
    } finally {
        bitmap.recycle()
    }
}

private fun decodeImage(context: Context, uri: Uri, maxSide: Int): Bitmap {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Invalid image")
    val options = BitmapFactory.Options()
    while (longestSide / options.inSampleSize.coerceAtLeast(1) > maxSide * 2) {
        options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
    }
    val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        ?: throw IOException("Cannot read image")
    val orientation = try {
        resolver.openInputStream(uri)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        }
    } catch (_: IOException) { null }

    val transform = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { transform.setRotate(90f); transform.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { transform.setRotate(-90f); transform.postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(-90f)
    }
    val scale = (maxSide.toFloat() / maxOf(bitmap.width, bitmap.height)).coerceAtMost(1f)
    transform.postScale(scale, scale)
    if (transform.isIdentity) return bitmap
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, transform, true).also {
        if (it !== bitmap) bitmap.recycle()
    }
}
