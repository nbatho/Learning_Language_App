package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.languagelearning.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    background: StudyColor = StudyColor.Primary,
    foreground: StudyColor = if (background == StudyColor.Primary) StudyColor.OnPrimary else StudyColor.Heading,
    border: StudyColor? = null, align: TextAlign = TextAlign.Center, enabled: Boolean = true,
    loading: Boolean = false) {
    val primary = background == StudyColor.Primary
    val edge = (border ?: if (primary) StudyColor.PrimaryEdge else StudyColor.InputBorder).resolve()
    val textColor = if (foreground == StudyColor.Primary || foreground == StudyColor.Text) StudyColor.Heading else foreground
    val shape = RoundedCornerShape(12.dp)
    val loadingLabel = stringResource(R.string.operation_loading)
    // A solid bottom edge provides depth; no elevation or blurred shadow.
    Box(modifier.fillMaxWidth().clip(shape)
        .background(edge)
        .padding(bottom = if (primary) 2.dp else 0.dp)) {
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .semantics { if (loading) stateDescription = loadingLabel },
            enabled = enabled && !loading, shape = shape, elevation = null,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (background == StudyColor.Transparent) StudyColor.Surface.resolve() else background.resolve(),
                contentColor = textColor.resolve(), disabledContainerColor = StudyColor.Track.resolve(),
                disabledContentColor = StudyColor.Muted.resolve()),
            border = BorderStroke(2.dp, edge), contentPadding = PaddingValues(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (loading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = StudyColor.Heading.resolve())
                Text(label, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, textAlign = align)
            }
        }
    }
}
