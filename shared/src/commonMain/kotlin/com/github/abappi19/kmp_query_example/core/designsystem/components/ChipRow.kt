package com.github.abappi19.kmp_query_example.core.designsystem.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** A horizontally scrolling row of chips that also works with a mouse (see [mouseHorizontalScroll]). */
@Composable
fun ChipRow(modifier: Modifier = Modifier, content: LazyListScope.() -> Unit) {
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        modifier = modifier.mouseHorizontalScroll(state),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/**
 * A filter chip without the hover lift. Material raises a chip 1dp on hover, and on the web canvas
 * that shadow fills the see-through chip with grey and leaves a light box behind the label. Flat
 * chips get the same hover tint as every other button.
 */
@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) =
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) }, elevation = null)

/**
 * Touch already scrolls a horizontal list, but a mouse can't: the wheel only moves vertically and
 * click-dragging does nothing. This turns the wheel into sideways scrolling and lets you drag the
 * row with the mouse. A drag only starts after a few pixels, so clicking a chip still works.
 */
fun Modifier.mouseHorizontalScroll(state: ScrollableState, wheelStep: Float = 64f): Modifier = pointerInput(state) {
    val slop = 8.dp.toPx()
    var dragged = 0f
    awaitPointerEventScope {
        while (true) {
            // Initial pass so we see the drag before the chips do, and can claim it once it's a real drag.
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            when (event.type) {
                PointerEventType.Scroll -> {
                    val delta = change.scrollDelta.let { if (abs(it.y) > abs(it.x)) it.y else it.x }
                    if (delta != 0f && state.dispatchRawDelta(delta * wheelStep) != 0f) change.consume()
                }
                PointerEventType.Press -> dragged = 0f
                PointerEventType.Move -> if (change.type == PointerType.Mouse && change.pressed) {
                    val dx = change.position.x - change.previousPosition.x
                    dragged += abs(dx)
                    if (dragged > slop) {
                        state.dispatchRawDelta(-dx)
                        change.consume()
                    }
                }
            }
        }
    }
}
