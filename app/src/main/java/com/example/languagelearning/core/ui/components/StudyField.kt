package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.v2.V2Asset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.languagelearning.core.ui.theme.*

/** UI-only draft: no validation, disk write or repository call. */
@Composable
fun StudyField(label: String, example: String, supporting: String, modifier: Modifier = Modifier,
    password: Boolean = false, multiline: Boolean = false) {
    var value by rememberSaveable { mutableStateOf("") }
    StudyField(label, example, supporting, value, { value = it }, modifier, password, multiline)
}

@Composable
fun StudyField(label: String, example: String, supporting: String, value: String, onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier, password: Boolean = false, multiline: Boolean = false,
    error: String? = null, enabled: Boolean = true, keyboardType: KeyboardType? = null, fieldBorder: StudyColor? = null,
    imeAction: ImeAction = if (multiline) ImeAction.Default else ImeAction.Done,
    onImeAction: (() -> Unit)? = null, autofill: ContentType? = null,
    trailing: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    showLabel: Boolean = true,
    radius: Int = 14,
    useV2Border: Boolean = false,
) {
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var passwordVisible by remember { mutableStateOf(false) }
    val type = keyboardType ?: if (password) KeyboardType.Password else KeyboardType.Text
    val outline = if (useV2Border) fieldBorder ?: StudyColor.Border else when (fieldBorder) {
        null, StudyColor.Border, StudyColor.Outline -> StudyColor.InputBorder
        else -> fieldBorder
    }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showLabel) StudyText(label, size = 13, lineHeight = 18, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
        BasicTextField(value = value, onValueChange = onValueChange, enabled = enabled,
            modifier = Modifier.fillMaxWidth().background(StudyColor.Surface.resolve(), RoundedCornerShape(radius.dp))
                .border(2.dp, (if (error != null) StudyColor.Error else outline).resolve(), RoundedCornerShape(radius.dp))
                .padding(start = 16.dp, end = if (password || trailing != null) 4.dp else 16.dp,
                    top = if (password || trailing != null) 4.dp else 15.dp,
                    bottom = if (password || trailing != null) 4.dp else 15.dp)
                .heightIn(min = if (multiline) 112.dp else 24.dp)
            .semantics {
                contentDescription = label
                autofill?.let { contentType = it }
                error?.let { error(it) }
            },
            singleLine = !multiline,
            textStyle = TextStyle(fontFamily = Nunito, fontSize = 17.sp, lineHeight = 24.sp,
                fontWeight = FontWeight.Bold, color = StudyColor.Heading.resolve()),
            cursorBrush = SolidColor(StudyColor.Heading.resolve()),
            visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = type, imeAction = imeAction,
                autoCorrectEnabled = type == KeyboardType.Text),
            keyboardActions = KeyboardActions(
                onNext = { if (enabled) focus.moveFocus(FocusDirection.Down) },
                onDone = { if (enabled) { keyboard?.hide(); onImeAction?.invoke() } },
                onSearch = { if (enabled) { keyboard?.hide(); onImeAction?.invoke() } },
            ),
            decorationBox = { inner ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    leading?.invoke()
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && !password && example.isNotBlank()) StudyText(example, size = 15, lineHeight = 24,
                            weight = FontWeight.Normal, color = StudyColor.Muted)
                        inner()
                    }
                    if (password) {
                        val description = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password)
                        IconButton({ passwordVisible = !passwordVisible }, Modifier.semantics { contentDescription = description }, enabled) {
                            V2Asset("1258b.svg", Modifier.size(22.dp))
                        }
                    }
                    trailing?.invoke()
                }
            })
        if (error != null) StudyText(error, size = 12, lineHeight = 17, color = StudyColor.Error)
        else if (supporting.isNotBlank()) StudyText(supporting, size = 12, lineHeight = 17, color = StudyColor.Muted)
    }
}
