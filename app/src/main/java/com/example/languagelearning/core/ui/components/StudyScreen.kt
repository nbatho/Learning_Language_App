package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve

/** The app shell owns insets and tabs; nested screens never apply them twice. */
@Composable
fun StudyScreen(modifier: Modifier = Modifier, gap: Int = 16,
    footer: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(StudyColor.Background.resolve()), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            // Compact landscape / keyboard: every action remains reachable by scrolling.
            if (maxHeight < 420.dp) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(gap.dp)) {
                    content()
                    footer?.invoke()
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(gap.dp), content = content)
                    footer?.let { Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) { it() } }
                }
            }
        }
    }
}
