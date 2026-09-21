package com.example.languagelearning.feature.chat.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatComposer(placeholder: String, sendLabel: String, onSend: () -> Unit) {
    var message by rememberSaveable { mutableStateOf("") }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = message, onValueChange = { message = it },
            modifier = Modifier.weight(1f), placeholder = { Text(placeholder) }, maxLines = 4)
        Button(onClick = {
            // TO-DO: Send the message through the chat ViewModel; do not fabricate an AI response.
            onSend()
        }, enabled = message.isNotBlank(), modifier = Modifier.heightIn(min = 52.dp)) { Text(sendLabel) }
    }
}
