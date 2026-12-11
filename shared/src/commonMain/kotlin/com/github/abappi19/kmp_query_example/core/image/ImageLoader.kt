package com.github.abappi19.kmp_query_example.core.image

import androidx.compose.runtime.Composable
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import com.github.abappi19.kmp_query_example.core.network.httpClient

// Images share the app's Ktor client. Coil keeps decoded images in a memory cache and the raw
// bytes in a disk cache (Android, iOS, desktop), so thumbnails don't hit the network twice.
// On the web the browser's own HTTP cache does that job.
@Composable
fun ProvideImageLoader() = setSingletonImageLoaderFactory { context ->
    ImageLoader.Builder(context)
        .components { add(KtorNetworkFetcherFactory(httpClient)) }
        .crossfade(true)
        .build()
}
