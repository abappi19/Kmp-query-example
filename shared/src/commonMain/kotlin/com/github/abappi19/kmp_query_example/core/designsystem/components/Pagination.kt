package com.github.abappi19.kmp_query_example.core.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * `« ‹ 1 2 3 › »`: first, previous, a small window of page numbers around the current one, next
 * and last. Pages are zero-based in code and shown one-based. [enabled] lets callers block jumps,
 * for example while the page they just asked for is still loading.
 */
@Composable
fun Pagination(page: Int, pageCount: Int, onPage: (Int) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) = Row(
    modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
) {
    val last = pageCount - 1
    PageButton("«", "First page", enabled && page > 0) { onPage(0) }
    PageButton("‹", "Previous page", enabled && page > 0) { onPage(page - 1) }
    pageWindow(page, pageCount).forEach { p ->
        if (p == page) {
            FilledIconButton(onClick = {}, shape = CircleShape, modifier = Modifier.size(40.dp)) { Text("${p + 1}", style = MaterialTheme.typography.labelLarge) }
        } else {
            PageButton("${p + 1}", "Page ${p + 1}", enabled) { onPage(p) }
        }
    }
    PageButton("›", "Next page", enabled && page < last) { onPage(page + 1) }
    PageButton("»", "Last page", enabled && page < last) { onPage(last) }
}

/** Up to [size] page numbers centred on [page], clamped to the ends. */
internal fun pageWindow(page: Int, pageCount: Int, size: Int = 3): List<Int> {
    if (pageCount <= 0) return emptyList()
    val count = size.coerceAtMost(pageCount)
    val start = (page - count / 2).coerceIn(0, pageCount - count)
    return (start until start + count).toList()
}

@Composable
private fun PageButton(text: String, label: String, enabled: Boolean, onClick: () -> Unit) =
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(40.dp)) {
        // The label is for screen readers; the glyph alone would be read as punctuation.
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { contentDescription = label })
    }
