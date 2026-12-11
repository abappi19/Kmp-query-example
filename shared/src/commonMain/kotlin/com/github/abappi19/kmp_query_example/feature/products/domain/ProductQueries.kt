package com.github.abappi19.kmp_query_example.feature.products.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.products.data.ProductApi
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import dev.axonpack.kmpquery.InfiniteData
import dev.axonpack.kmpquery.InfiniteOptions
import dev.axonpack.kmpquery.InfiniteQuery
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryOptions
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.QueryResult
import dev.axonpack.kmpquery.compose.rememberInfiniteQuery
import dev.axonpack.kmpquery.compose.rememberQuery
import dev.axonpack.kmpquery.persist

// dummyjson pages by skip/limit. The next page starts where the last one ended, until we reach total.
private val feedPaging = InfiniteOptions<ProductPage, Int>(initialPageParam = 0) { last, _, _, _ ->
    (last.skip + last.limit).takeIf { it < last.total }
}

// The loaded pages are saved to disk, so after a restart the grid shows up straight away
// while kmp-query quietly refetches it in the background.
@Composable
fun rememberProductFeed(): InfiniteQuery<ProductPage, Int> = LocalQueryClient.current.rememberInfiniteQuery(
    QueryKeys.products.list,
    feedPaging,
    { persist<InfiniteData<ProductPage, Int>>() },
) { skip -> ProductApi.page(skip) }

// Detail is persisted, so a product you've opened before shows up instantly, even offline after a restart.
private val detailOptions: QueryOptions.() -> Unit = { persist<Product>() }

@Composable
fun rememberProduct(id: Int): QueryResult<Product> =
    rememberQuery(QueryKeys.products.detail(id), detailOptions) { ProductApi.product(id) }

// Warm the cache before the user lands on the detail. Fresh data is left alone, so calling this
// on every hover is cheap.
suspend fun QueryClient.prefetchProduct(id: Int) =
    prefetchQuery(QueryKeys.products.detail(id), detailOptions) { ProductApi.product(id) }
