package com.github.abappi19.kmp_query_example.feature.cache.presentation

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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.network.Connectivity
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CacheScreen() {
    val client = LocalQueryClient.current
    Scaffold(topBar = { TopAppBar(title = { Text("Cache") }) }) { padding ->
        BoxWithConstraints(Modifier.padding(padding)) {
            // Controls beside the entry list on wide windows, above it on narrow ones.
            if (maxWidth >= 840.dp) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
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

    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Network", style = MaterialTheme.typography.titleMedium)
            Text(if (systemOnline) "Your device is online" else "Your device is offline")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Pretend I'm offline")
                    Text(
                        "Fetches pause instead of failing, and pick up again when you switch this off.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(forcedOffline, onCheckedChange = { Connectivity.forcedOffline.value = it })
            }
            Text("Fetching now: ${rememberIsFetching()} · Mutations running: ${rememberIsMutating()}")
        }
    }

    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Everything at once", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Marks every entry stale and refetches the ones on screen.
                OutlinedButton(onClick = { client.invalidateQueries() }) { Text("Invalidate") }
                // Refetches what's on screen, but only entries that are already stale.
                OutlinedButton(onClick = { client.refetchQueries(onlyStale = true) }) { Text("Refetch stale") }
                // Stops requests in flight. Whatever data was there stays.
                OutlinedButton(onClick = { client.cancelQueries() }) { Text("Cancel fetches") }
                // Back to "never loaded", then refetches what's on screen.
                OutlinedButton(onClick = { client.resetQueries() }) { Text("Reset") }
                // Forgets everything, including what's saved on disk.
                OutlinedButton(onClick = { client.removeQueries() }) { Text("Clear cache") }
            }
        }
    }
}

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

    LazyColumn(contentPadding = PaddingValues(16.dp)) {
        item { header() }
        item { Text("${entries.size} cached queries", style = MaterialTheme.typography.titleMedium) }
        items(entries, key = { it.key.parts.joinToString("|") }) { entry ->
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(entry.key.parts.joinToString(" › "), style = MaterialTheme.typography.bodyMedium)
                    Text(entry.state.describe(now), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { client.invalidateQueries(entry.key) }) { Icon(Icons.Filled.Refresh, "Invalidate") }
                IconButton(onClick = { client.removeQueries(entry.key) }) { Icon(Icons.Filled.Delete, "Remove") }
            }
            HorizontalDivider()
        }
    }
}

private fun QueryState<Any?>?.describe(now: Long): String {
    if (this == null) return "gone"
    val age = if (dataUpdatedAt == 0L) "no data yet" else "updated ${(now - dataUpdatedAt) / 1000}s ago"
    return listOfNotNull(
        status.name.lowercase(),
        fetchStatus.name.lowercase(),
        age,
        "restoring from disk".takeIf { isRestoring },
        "error: ${error?.message}".takeIf { error != null },
    ).joinToString(" · ")
}
