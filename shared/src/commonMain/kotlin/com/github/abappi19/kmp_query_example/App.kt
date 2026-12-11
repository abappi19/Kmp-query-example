package com.github.abappi19.kmp_query_example

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.isOnline
import com.github.abappi19.kmp_query_example.core.query.queryClient
import dev.axonpack.kmpquery.compose.QueryClientProvider

@Composable
fun App() = QueryClientProvider(queryClient, connectivity = isOnline) {
    MaterialTheme {
        Text("KMP Query example")
    }
}
