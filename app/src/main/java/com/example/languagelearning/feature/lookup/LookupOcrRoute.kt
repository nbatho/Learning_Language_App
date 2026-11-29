package com.example.languagelearning.feature.lookup

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.icu.text.BreakIterator
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.LightPalette
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import java.io.File
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun LookupImageRoute(viewModel: LookupViewModel, actions: ScreenActions, camera: Boolean,
    courseId: String?, learningLanguage: String) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedUri by rememberSaveable { mutableStateOf<String?>(null) }
    var cameraFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    val cache = remember(context) { File(context.cacheDir, "ocr") }
    val selected = selectedUri?.let(Uri::parse)
    val preview by produceState<Bitmap?>(null, selected) {
        value = null
        if (selected != null) {
            try {
                value = previewOcrImage(context, selected)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                status = context.getString(R.string.ocr_image_unreadable)
            }
        }
    }
    fun deleteCapture() {
        cameraFileName?.let { File(cache, it).delete() }
        cameraFileName = null
    }
    val exit = {
        deleteCapture()
        actions.back()
    }
    BackHandler(onBack = exit)

    val openGallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            status = null
            selectedUri = uri.toString()
        }
    }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { captured ->
        val file = cameraFileName?.let { File(cache, it) }
        if (captured && file != null) {
            selectedUri = FileProvider.getUriForFile(context, "${context.packageName}.ocr-images", file).toString()
        } else {
            deleteCapture()
        }
    }

    fun pickImage() {
        status = null
        if (!camera) {
            try {
                openGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (_: ActivityNotFoundException) {
                status = context.getString(R.string.ocr_gallery_unavailable)
            }
            return
        }
        selectedUri = null
        deleteCapture()
        try {
            cache.mkdirs()
            val staleBefore = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            cache.listFiles()?.filter { it.name.startsWith("capture-") && it.lastModified() < staleBefore }
                ?.forEach { it.delete() }
            val file = File.createTempFile("capture-", ".jpg", cache)
            cameraFileName = file.name
            takePicture.launch(FileProvider.getUriForFile(context, "${context.packageName}.ocr-images", file))
        } catch (_: ActivityNotFoundException) {
            deleteCapture()
            status = context.getString(R.string.ocr_camera_unavailable)
        } catch (_: SecurityException) {
            deleteCapture()
            status = context.getString(R.string.ocr_camera_unavailable)
        } catch (_: IOException) {
            deleteCapture()
            status = context.getString(R.string.ocr_image_unreadable)
        }
    }

    fun scan() {
        val image = selected ?: return
        if (sending) return
        sending = true
        status = null
        scope.launch {
            try {
                val encoded = try {
                    encodeOcrImage(context, image)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    status = context.getString(R.string.ocr_image_unreadable)
                    return@launch
                }
                viewModel.recognizeImage(courseId.takeIf { state.languageCode == learningLanguage }, encoded)
                if (camera) {
                    selectedUri = null
                    deleteCapture()
                }
                actions.navigate(LookupRoutes.OcrConfirmation)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                status = errorMessage(error)
            } finally {
                sending = false
            }
        }
    }

    StudyScreen(topPadding = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (selected == null) {
                StudyButton(stringResource(if (camera) R.string.ocr_capture else R.string.v2_lookup_07_005), ::pickImage)
            } else {
                StudyButton(stringResource(R.string.v2_lookup_05_007), ::scan, loading = sending, enabled = preview != null)
                StudyButton(stringResource(if (camera) R.string.ocr_capture_again else R.string.ocr_select_other),
                    ::pickImage, background = StudyColor.Surface, border = StudyColor.Outline, enabled = !sending)
            }
            if (camera && selected == null) {
                StudyButton(stringResource(R.string.v2_lookup_04_008), { actions.replace(LookupRoutes.ChooseImage) },
                    background = StudyColor.Surface, border = StudyColor.Outline)
            }
        }
    }) {
        V2TopBar(stringResource(if (camera) R.string.v2_lookup_04_001 else R.string.v2_lookup_05_001),
            stringResource(if (camera) R.string.v2_lookup_04_002 else R.string.v2_lookup_05_002), exit)
        StudyText(stringResource(R.string.ocr_upload_notice), size = 14, lineHeight = 20, color = StudyColor.Muted)
        val image = preview
        val frame = RoundedCornerShape(24.dp)
        Box(Modifier.fillMaxWidth().height(330.dp).clip(frame)
            .background(if (camera) LightPalette.heading else StudyColor.Track.resolve()), contentAlignment = Alignment.Center) {
            if (image != null) {
                Image(image.asImageBitmap(), stringResource(R.string.ocr_image_preview),
                    Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            } else {
                Box(Modifier.fillMaxWidth(.74f).height(130.dp).border(2.dp,
                    (if (camera) StudyColor.Primary else StudyColor.Border).resolve(), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) {
                    V2IconBadge(if (camera) "68681.svg" else "b5252.svg",
                        if (camera) StudyColor.Highlight else StudyColor.Surface)
                }
            }
        }
        if (camera && selected == null) {
            StudyText(stringResource(R.string.v2_lookup_04_005), size = 13, lineHeight = 18, color = StudyColor.Muted)
        }
        OperationStatus(status, null)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LookupOcrConfirmationRoute(viewModel: LookupViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val result = state.ocrResult
    val original = result?.text.orEmpty()
    var text by rememberSaveable(original) { mutableStateOf(original) }
    var selected by rememberSaveable(original) { mutableStateOf<String?>(null) }
    val tokens = remember(text, state.languageCode, result) {
        val sources = if (text == original && !result?.regions.isNullOrEmpty()) result?.regions.orEmpty() else listOf(text)
        recognizedWords(sources, state.languageCode)
    }
    val query = selected ?: text.trim()
    val canSearch = query.isNotEmpty() && query.length <= 200
    StudyScreen(topPadding = 12, footer = {
        StudyButton(stringResource(if (selected == null) R.string.v2_lookup_11_017 else R.string.v2_lookup_06_015), {
            viewModel.searchAgain(query)
            actions.navigate(LookupRoutes.LookupResults)
        }, enabled = canSearch)
    }) {
        V2TopBar(stringResource(R.string.v2_lookup_06_001), stringResource(R.string.v2_lookup_06_002), actions.back)
        StudyText(stringResource(if (original.isBlank()) R.string.ocr_no_text else R.string.v2_lookup_06_003),
            size = 14, lineHeight = 20, color = StudyColor.Muted)
        if (tokens.isNotEmpty()) {
            FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tokens.forEach { token ->
                    V2Chip(token, selected == token) { selected = token.takeUnless { it == selected } }
                }
            }
        }
        StudyField(stringResource(R.string.v2_lookup_06_012), stringResource(R.string.ocr_edit_hint),
            stringResource(R.string.v2_lookup_06_014), text, { text = it.take(20_000); selected = null },
            multiline = true, useV2Border = true, radius = 12,
            error = if (query.length > 200) stringResource(R.string.ocr_choose_shorter) else null)
    }
}

internal fun recognizedWords(regions: List<String>, languageCode: String): List<String> {
    val iterator = BreakIterator.getWordInstance(if (languageCode == "zh") Locale.SIMPLIFIED_CHINESE else Locale.ENGLISH)
    val words = linkedSetOf<String>()
    for (region in regions) {
        iterator.setText(region)
        var start = iterator.first()
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            val token = region.substring(start, end).trim()
            if (token.length in 1..40 && token.any(Char::isLetterOrDigit)) words.add(token)
            if (words.size == 24) return words.toList()
            start = end
            end = iterator.next()
        }
    }
    return words.toList()
}
