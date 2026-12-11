package com.github.abappi19.kmp_query_example.feature.products.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.products.data.ProductApi
import com.github.abappi19.kmp_query_example.feature.products.data.model.Category
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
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
import dev.axonpack.kmpquery.keepPreviousData
import dev.axonpack.kmpquery.persist
import kotlin.time.Duration.Companion.days

// dummyjson pages by skip/limit. The next page starts where the last one ended, until we reach total.
private val feedPaging = InfiniteOptions<ProductPage, Int>(initialPageParam = 0) { last, _, _, _ ->
    (last.skip + last.limit).takeIf { it < last.total }
}

// The "all" and category feeds are saved to disk, so after a restart the grid shows up straight
// away while kmp-query quietly refetches it. One-off searches stay in memory and get garbage
// collected, otherwise storage would fill up with every word anyone ever typed.
@Composable
fun rememberProductFeed(filter: ProductFilter): InfiniteQuery<ProductPage, Int> {
    val client = LocalQueryClient.current
    return client.rememberInfiniteQuery(
        QueryKeys.products.feed(filter),
        feedPaging,
        {
            if (filter.query.isEmpty()) persist<InfiniteData<ProductPage, Int>>()
            // While a new search or category loads, keep showing the old grid instead of a spinner.
            placeholderData = keepPreviousData
        },
    ) { skip -> productEdits.read(client).applyTo(filter, ProductApi.page(filter, skip)) }
}

// Categories hardly ever change, so we keep them for a day and on disk.
@Composable
fun rememberCategories(): QueryResult<List<Category>> = rememberQuery(
    QueryKeys.products.categories,
    {
        staleTime = 1.days
        persist<List<Category>>()
    },
) { ProductApi.categories() }

// Detail is persisted, so a product you've opened before shows up instantly, even offline after a restart.
private val detailOptions: QueryOptions.() -> Unit = { persist<Product>() }

@Composable
fun rememberProduct(id: Int): QueryResult<Product> =
    LocalQueryClient.current.let { client -> rememberQuery(QueryKeys.products.detail(id), detailOptions) { client.loadProduct(id) } }

// A product you added only exists on this device, so dummyjson is never asked for it. Server
// products get your edits laid on top.
private suspend fun QueryClient.loadProduct(id: Int): Product {
    val edits = productEdits.read(this)
    return edits.added(id) ?: edits.applyTo(ProductApi.product(id))
}

// Warm the cache before the user lands on the detail. Fresh data is left alone, so calling this
// on every hover is cheap.
suspend fun QueryClient.prefetchProduct(id: Int) =
    prefetchQuery(QueryKeys.products.detail(id), detailOptions) { loadProduct(id) }
