package com.github.abappi19.kmp_query_example.core.query

import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.filter

/**
 * An interaction source that runs [prefetch] when the pointer hovers (desktop, web) or a finger goes
 * down (touch). Hand it to a clickable card and its detail is usually cached before the click lands.
 * kmp-query skips the request when the data is still fresh, so repeated hovers cost nothing.
 */
@Composable
fun rememberPrefetchOnIntent(key: Any?, enabled: Boolean = true, prefetch: suspend () -> Unit): MutableInteractionSource {
    val interactions = remember { MutableInteractionSource() }
    LaunchedEffect(interactions, key, enabled) {
        if (!enabled) return@LaunchedEffect
        interactions.interactions
            .filter { it is HoverInteraction.Enter || it is PressInteraction.Press }
            .collect { prefetch() }
    }
    return interactions
}
