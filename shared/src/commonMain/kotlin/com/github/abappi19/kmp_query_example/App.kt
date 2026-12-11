package com.github.abappi19.kmp_query_example

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.designsystem.AppTheme
import com.github.abappi19.kmp_query_example.core.image.ProvideImageLoader
import com.github.abappi19.kmp_query_example.core.navigation.AppNavigation
import com.github.abappi19.kmp_query_example.core.query.isOnline
import com.github.abappi19.kmp_query_example.core.query.queryClient
import dev.axonpack.kmpquery.compose.QueryClientProvider

@Composable
fun App() {
    ProvideImageLoader()
    QueryClientProvider(queryClient, connectivity = isOnline) {
        AppTheme { AppNavigation() }
    }
}
