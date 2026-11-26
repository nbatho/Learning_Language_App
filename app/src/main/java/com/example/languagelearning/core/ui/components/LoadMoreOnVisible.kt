package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp

/**
 * Placed after the last item of a scrolling column: asks for the next page once it scrolls into
 * view. Screens are plain scrolling columns, so a clipped-bounds check replaces a lazy list.
 */
@Composable
fun LoadMoreOnVisible(enabled: Boolean, onLoadMore: () -> Unit) {
    val load = rememberUpdatedState(onLoadMore)
    val active = rememberUpdatedState(enabled)
    Box(Modifier.fillMaxWidth().height(1.dp).onGloballyPositioned { coordinates ->
        if (active.value && coordinates.boundsInWindow().height > 0f) load.value()
    })
}
