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
fun StudyScreen(modifier: Modifier = Modifier, gap: Int = 16, topPadding: Int = 16,
    horizontalPadding: Int = 24, footerHorizontalPadding: Int = horizontalPadding,
    footerVerticalPadding: Int = 12,
    centerContent: Boolean = false,
    footer: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(StudyColor.Background.resolve()), contentAlignment = Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
            // Compact landscape / keyboard: every action remains reachable by scrolling.
            if (maxHeight < 420.dp) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = horizontalPadding.dp, vertical = topPadding.dp),
                    verticalArrangement = Arrangement.spacedBy(gap.dp)) {
                    content()
                    footer?.invoke()
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight)
                            .padding(start = horizontalPadding.dp, end = horizontalPadding.dp, top = topPadding.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(gap.dp, if (centerContent) Alignment.CenterVertically else Alignment.Top), content = content)
                    }
                    footer?.let { Box(Modifier.fillMaxWidth().padding(horizontal = footerHorizontalPadding.dp, vertical = footerVerticalPadding.dp)) { it() } }
                }
            }
        }
    }
}
