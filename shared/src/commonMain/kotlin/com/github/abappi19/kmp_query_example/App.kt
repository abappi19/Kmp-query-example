package com.github.abappi19.kmp_query_example

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.designsystem.AppTheme
import com.github.abappi19.kmp_query_example.core.image.ProvideImageLoader
import com.github.abappi19.kmp_query_example.core.network.Connectivity
import com.github.abappi19.kmp_query_example.core.navigation.AppNavigation
import com.github.abappi19.kmp_query_example.core.query.queryClient
import dev.axonpack.kmpquery.compose.QueryClientProvider

@Composable
fun App() {
    ProvideImageLoader()
    // connectivity: when we come back online, stale queries on screen refetch.
    QueryClientProvider(queryClient, connectivity = Connectivity.online) {
        AppTheme { AppNavigation() }
    }
}
