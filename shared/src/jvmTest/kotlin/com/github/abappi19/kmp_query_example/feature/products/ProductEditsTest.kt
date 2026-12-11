package com.github.abappi19.kmp_query_example.feature.products

import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import com.github.abappi19.kmp_query_example.feature.products.domain.ProductEdits
import kotlin.test.Test
import kotlin.test.assertEquals

// dummyjson forgets every write, so these edits are what make a refetch show your changes.
class ProductEditsTest {
    private fun summary(id: Int, category: String = "beauty") = ProductSummary(id, "p$id", 1.0, "", category = category)
    private fun serverPage(skip: Int = 0) = ProductPage(listOf(summary(1), summary(2), summary(3)), total = 100, skip = skip, limit = 3)
    private val mine = Product(1_000_000, "Linen chair", "", "furniture", 50.0)

    private val edits = ProductEdits()
        .add(mine)
        .edit(2, ProductDraft("Renamed", 9.0, "", "beauty"))
        .delete(3)

    @Test
    fun refetchedPageKeepsYourAddsEditsAndDeletes() {
        val page = edits.applyTo(ProductFilter(), serverPage())
        assertEquals(listOf(1_000_000, 1, 2), page.products.map { it.id })
        assertEquals("Renamed", page.products.last().title)
        assertEquals(101, page.total)
    }

    @Test
    fun yourProductsOnlyShowUpWhereTheyBelong() {
        assertEquals(listOf(1, 2), edits.applyTo(ProductFilter(category = "beauty"), serverPage()).products.map { it.id })
        assertEquals(listOf(1_000_000), edits.applyTo(ProductFilter(query = "linen"), serverPage().copy(products = emptyList())).products.map { it.id })
        // Only on the first page, not repeated on every page.
        assertEquals(listOf(1, 2), edits.applyTo(ProductFilter(), serverPage(skip = 3)).products.map { it.id })
    }

    @Test
    fun editingOrDeletingYourOwnProductNeverTouchesServerEdits() {
        val changed = edits.edit(1_000_000, ProductDraft("Oak chair", 60.0, "", "furniture"))
        assertEquals("Oak chair", changed.added(1_000_000)?.title)
        assertEquals(setOf(2), changed.updated.keys)
        assertEquals(emptyList(), changed.delete(1_000_000).added)
    }
}
