package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyAudio(onPlay: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        IconButton(onClick = onPlay, modifier = Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_play), "Phát âm thanh", Modifier.size(24.dp),
                tint = StudyColor.Primary.resolve())
        }
        Box(Modifier.weight(1f).height(8.dp).background(StudyColor.Border.resolve(), RoundedCornerShape(4.dp)))
    }
}
