package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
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
    error: String? = null, enabled: Boolean = true, keyboardType: KeyboardType? = null, fieldBorder: StudyColor? = null) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StudyText(label, size = 13, lineHeight = 18, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
        BasicTextField(value = value, onValueChange = onValueChange, enabled = enabled,
            modifier = Modifier.fillMaxWidth().background(StudyColor.Surface.resolve(), RoundedCornerShape(14.dp))
                .border(2.dp, (if (error != null) StudyColor.Error else fieldBorder ?: StudyColor.Border).resolve(), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 15.dp).heightIn(min = if (multiline) 112.dp else 24.dp)
            .semantics { contentDescription = label },
            singleLine = !multiline,
            textStyle = TextStyle(fontFamily = Nunito, fontSize = 17.sp, lineHeight = 24.sp,
                fontWeight = FontWeight.Bold, color = StudyColor.Heading.resolve()),
            cursorBrush = SolidColor(StudyColor.Heading.resolve()),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType ?: when {
                password -> KeyboardType.Password
                label.contains("Email", true) -> KeyboardType.Email
                else -> KeyboardType.Text
            }),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && !password && example.isNotBlank()) StudyText(example, size = 15, lineHeight = 24,
                        weight = FontWeight.Normal, color = StudyColor.Muted)
                    inner()
                }
            })
        if (error != null) StudyText(error, size = 12, lineHeight = 17, color = StudyColor.Error)
        else if (supporting.isNotBlank()) StudyText(supporting, size = 12, lineHeight = 17, color = StudyColor.Muted)
    }
}
