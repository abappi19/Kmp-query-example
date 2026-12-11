package com.github.abappi19.kmp_query_example.feature.products

import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import com.github.abappi19.kmp_query_example.feature.products.domain.Feed
import com.github.abappi19.kmp_query_example.feature.products.domain.editFeeds
import com.github.abappi19.kmp_query_example.feature.products.domain.prepend
import com.github.abappi19.kmp_query_example.feature.products.domain.restore
import com.github.abappi19.kmp_query_example.feature.products.domain.snapshot
import dev.axonpack.kmpquery.InfiniteData
import dev.axonpack.kmpquery.QueryClient
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

// The optimistic writes touch every cached feed, so make sure they edit the right pages
// and that a rollback really puts everything back.
class OptimisticCacheTest {
    private fun item(id: Int) = ProductSummary(id, "p$id", 1.0, "")
    private fun page(vararg ids: Int) = ProductPage(ids.map(::item), total = 100, skip = 0, limit = 20)

    @Test
    fun editsEveryFeedThenRollsBack() = runBlocking {
        val client = QueryClient()
        val all = QueryKeys.products.feed(ProductFilter())
        val beauty = QueryKeys.products.feed(ProductFilter(category = "beauty"))
        val original = InfiniteData(listOf(page(1, 2), page(3)), listOf(0, 20))
        client.setQueryData(all, original)
        client.setQueryData(beauty, InfiniteData(listOf(page(2)), listOf(0)))

        val before = client.snapshot()
        client.editFeeds { list -> list.filterNot { it.id == 2 } }
        client.prepend(all, item(-1))

        // The new card lands on the first page only, and the deleted one is gone everywhere.
        assertEquals(listOf(-1, 1), client.getQueryData<Feed>(all)!!.pages[0].products.map { it.id })
        assertEquals(listOf(3), client.getQueryData<Feed>(all)!!.pages[1].products.map { it.id })
        assertEquals(emptyList(), client.getQueryData<Feed>(beauty)!!.pages[0].products)

        client.restore(before)
        assertEquals(original, client.getQueryData<Feed>(all))
        assertEquals(listOf(2), client.getQueryData<Feed>(beauty)!!.pages[0].products.map { it.id })
        client.close()
    }
}
