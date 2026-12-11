package com.github.abappi19.kmp_query_example.feature.cache.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.ScreenHeader
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Surface
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.network.Connectivity
import dev.axonpack.kmpquery.FetchStatus
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryKey
import dev.axonpack.kmpquery.QueryState
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.rememberIsFetching
import dev.axonpack.kmpquery.compose.rememberIsMutating
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

// A small window into kmp-query: what's cached, what each entry is doing, and buttons for the
// client methods the other screens don't need. Handy for seeing offline mode and persistence work.
@Composable
fun CacheScreen() {
    val client = LocalQueryClient.current
    val systemOnline by Connectivity.system.collectAsStateWithLifecycle()
    val forcedOffline by Connectivity.forcedOffline.collectAsStateWithLifecycle()
    val network = when {
        forcedOffline -> "Pretending to be offline"
        systemOnline -> "Online"
        else -> "Offline"
    }
    Scaffold(topBar = { ScreenHeader(title = "Cache", subtitle = network) }) { padding ->
        BoxWithConstraints(Modifier.padding(padding)) {
            // Controls beside the entry list on wide windows, above it on narrow ones.
            if (maxWidth >= 840.dp) {
                Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Controls(client, Modifier.width(360.dp).verticalScroll(rememberScrollState()))
                    Entries(client, header = {})
                }
            } else {
                Entries(client, header = { Controls(client, Modifier.padding(bottom = 16.dp)) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Controls(client: QueryClient, modifier: Modifier = Modifier) = Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    val systemOnline by Connectivity.system.collectAsStateWithLifecycle()
    val forcedOffline by Connectivity.forcedOffline.collectAsStateWithLifecycle()

    Section("Network") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusDot(if (systemOnline) Online else Offline)
            Text(if (systemOnline) "Your device is online" else "Your device is offline")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Pretend I'm offline", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Fetches pause instead of failing, and pick up again when you switch this off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(forcedOffline, onCheckedChange = { Connectivity.forcedOffline.value = it })
        }
        Text(
            "Fetching now: ${rememberIsFetching()} · Mutations running: ${rememberIsMutating()}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Section("Everything at once") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Marks every entry stale and refetches the ones on screen.
            FilledTonalButton(onClick = { client.invalidateQueries() }) { Text("Invalidate") }
            // Refetches what's on screen, but only entries that are already stale.
            FilledTonalButton(onClick = { client.refetchQueries(onlyStale = true) }) { Text("Refetch stale") }
            // Stops requests in flight. Whatever data was there stays.
            FilledTonalButton(onClick = { client.cancelQueries() }) { Text("Cancel fetches") }
            // Back to "never loaded", then refetches what's on screen.
            FilledTonalButton(onClick = { client.resetQueries() }) { Text("Reset") }
            // Forgets everything, including what's saved on disk. Tinted red because it can't be undone.
            FilledTonalButton(
                onClick = { client.removeQueries() },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
            ) { Text("Clear cache") }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) = Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.fillMaxWidth(),
) {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

private val Online = Color(0xFF16A34A)
private val Offline = Color(0xFFDC2626)
private val Paused = Color(0xFFD97706)

@Composable
private fun StatusDot(color: Color) = Box(Modifier.size(10.dp).background(color, CircleShape))

private class Entry(val key: QueryKey, val state: QueryState<Any?>?)

@OptIn(ExperimentalTime::class)
@Composable
private fun Entries(client: QueryClient, header: @Composable () -> Unit) {
    // The cache isn't one observable list, so just take a fresh look every second.
    val entries by produceState(emptyList<Entry>(), client) {
        while (true) {
            value = client.getQueriesData<Any?>().map { (key, _) -> Entry(key, client.getQueryState(key)) }
                .sortedBy { it.key.parts.joinToString() }
            delay(1_000)
        }
    }
    val now = Clock.System.now().toEpochMilliseconds()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { header() }
        item { Text("${entries.size} cached queries", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 4.dp)) }
        items(entries, key = { it.key.parts.joinToString("|") }) { entry ->
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(entry.key.parts.joinToString(" › "), style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(entry.state)
                            Text(entry.state.describe(now), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { client.invalidateQueries(entry.key) }) { Icon(Icons.Filled.Refresh, "Invalidate") }
                    IconButton(onClick = { client.removeQueries(entry.key) }) { Icon(Icons.Filled.Delete, "Remove") }
                }
            }
        }
    }
}

// The one word that matters most for an entry, in a colour you can spot while scrolling.
@Composable
private fun StatusPill(state: QueryState<Any?>?) {
    val (label, color) = when {
        state == null -> "gone" to MaterialTheme.colorScheme.outline
        state.error != null -> "error" to Offline
        state.fetchStatus == FetchStatus.Fetching -> "fetching" to MaterialTheme.colorScheme.primary
        state.fetchStatus == FetchStatus.Paused -> "paused" to Paused
        else -> state.status.name.lowercase() to Online
    }
    Text(
        label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier.background(color.copy(alpha = 0.12f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

private fun QueryState<Any?>?.describe(now: Long): String {
    if (this == null) return "gone"
    val age = if (dataUpdatedAt == 0L) "no data yet" else "updated ${(now - dataUpdatedAt) / 1000}s ago"
    return listOfNotNull(
        age,
        "restoring from disk".takeIf { isRestoring },
        "error: ${error?.message}".takeIf { error != null },
    ).joinToString(" · ")
}
