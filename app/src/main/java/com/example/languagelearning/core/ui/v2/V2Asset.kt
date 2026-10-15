package com.example.languagelearning.core.ui.v2

import android.graphics.BitmapFactory
import android.graphics.Picture
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import com.caverock.androidsvg.SVG
import java.util.concurrent.ConcurrentHashMap

private val pictures = ConcurrentHashMap<String, Picture>()

/** Original downloaded Figma assets. No tracing, substitute glyphs, or remote runtime requests. */
@Composable
fun V2Asset(file: String, modifier: Modifier = Modifier, description: String? = null) {
    val resources = LocalContext.current.assets
    if (file.endsWith(".svg")) {
        val picture = remember(file) {
            pictures.getOrPut(file) { resources.open("figma_v2/$file").use { SVG.getFromInputStream(it).renderToPicture() } }
        }
        Canvas(modifier) {
            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                native.save()
                native.scale(size.width / picture.width, size.height / picture.height)
                native.drawPicture(picture)
                native.restore()
            }
        }
    } else {
        val bitmap = remember(file) { resources.open("figma_v2/$file").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
        Image(bitmap, description, modifier, contentScale = ContentScale.Fit)
    }
}
