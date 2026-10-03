package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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
    error: String? = null, enabled: Boolean = true, keyboardType: KeyboardType? = null) {
    StudyPanel(modifier, color = StudyColor.Surface, border = StudyColor.Border, radius = 12) {
        StudyText(label, size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
        BasicTextField(value = value, onValueChange = onValueChange, enabled = enabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = if (multiline) 112.dp else 28.dp)
            .semantics { contentDescription = label },
            singleLine = !multiline,
            textStyle = TextStyle(fontFamily = Quicksand, fontSize = 20.sp, lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold, color = StudyColor.Heading.resolve()),
            cursorBrush = SolidColor(StudyColor.Heading.resolve()),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType ?: when {
                password -> KeyboardType.Password
                label.contains("Email", true) -> KeyboardType.Email
                else -> KeyboardType.Text
            }),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) StudyText(example, size = 20, lineHeight = 28,
                        weight = FontWeight.SemiBold, color = StudyColor.Muted)
                    inner()
                }
            })
        if (error != null) StudyText(error, color = StudyColor.Error)
        else if (supporting.isNotBlank()) StudyText(supporting, color = StudyColor.Muted)
    }
}
