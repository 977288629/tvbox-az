package com.github.avbox.osc.ui.components

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

suspend fun LazyListState.centerOnItem(index: Int) {
    if (index < 0) return
    scrollToItem(index)
    val info = withTimeoutOrNull(500L) {
        snapshotFlow { layoutInfo }.first { state ->
            state.totalItemsCount > 0 && state.visibleItemsInfo.any { it.index == index }
        }
    } ?: return
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val viewportCenter = info.viewportSize.height / 2
    val itemCenter = item.offset + item.size / 2
    val delta = itemCenter - viewportCenter
    if (delta != 0) scrollBy(delta.toFloat())
}
