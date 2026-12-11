package com.github.abappi19.kmp_query_example.core.designsystem

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Text
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.dp
import com.github.abappi19.kmp_query_example.core.designsystem.components.mouseHorizontalScroll
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalComposeUiApi::class)
class MouseHorizontalScrollTest {
    private fun scene(state: LazyListState) = ImageComposeScene(400, 100) {
        LazyRow(state = state, modifier = Modifier.fillMaxSize().mouseHorizontalScroll(state)) {
            items(50) { Text("Chip $it", Modifier.width(80.dp)) }
        }
    }.also {
        it.render()
        // Pointer input handlers start lazily on the first event, and only run when the scene renders.
        // Hover once and render so they're listening before the real input arrives.
        it.sendPointerEvent(PointerEventType.Move, Offset(200f, 50f), type = PointerType.Mouse)
        it.render()
    }

    private fun moved(state: LazyListState) = state.firstVisibleItemIndex * 1000 + state.firstVisibleItemScrollOffset

    @Test
    fun wheelScrollsSideways() {
        val state = LazyListState()
        val scene = scene(state)
        scene.sendPointerEvent(PointerEventType.Scroll, Offset(200f, 50f), scrollDelta = Offset(0f, 3f), type = PointerType.Mouse)
        scene.render()
        assertTrue(moved(state) > 0, "the vertical wheel should move the row")
        scene.close()
    }

    @Test
    fun mouseDragScrollsOnlyPastTheSlop() {
        val state = LazyListState()
        val scene = scene(state)
        val primary = PointerButtons(isPrimaryPressed = true)
        scene.sendPointerEvent(PointerEventType.Press, Offset(300f, 50f), type = PointerType.Mouse, buttons = primary)
        scene.sendPointerEvent(PointerEventType.Move, Offset(297f, 50f), type = PointerType.Mouse, buttons = primary)
        scene.render()
        assertEquals(0, moved(state), "a tiny wobble is still a click, not a drag")
        scene.sendPointerEvent(PointerEventType.Move, Offset(150f, 50f), type = PointerType.Mouse, buttons = primary)
        scene.sendPointerEvent(PointerEventType.Release, Offset(150f, 50f), type = PointerType.Mouse)
        scene.render()
        assertTrue(moved(state) > 0, "dragging left should reveal more chips")
        scene.close()
    }
}
