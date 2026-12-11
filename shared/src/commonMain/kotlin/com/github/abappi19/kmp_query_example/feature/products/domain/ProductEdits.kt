package com.github.abappi19.kmp_query_example.feature.products.domain

import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.core.query.localStore
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import kotlinx.serialization.Serializable

// Products you add get ids from here up, far above dummyjson's (under 200), so they never clash.
internal const val LOCAL_PRODUCT_IDS = 1_000_000

internal fun isLocalProduct(id: Int) = id >= LOCAL_PRODUCT_IDS

/**
 * What you did to products that dummyjson won't remember: products you added (newest first),
 * edits to the server's products, and the ones you deleted. Every product fetch is passed through
 * this, so a refetch shows your changes instead of the server's untouched copy.
 */
@Serializable
data class ProductEdits(
    val added: List<Product> = emptyList(),
    val updated: Map<Int, ProductDraft> = emptyMap(),
    val deleted: Set<Int> = emptySet(),
    val nextId: Int = LOCAL_PRODUCT_IDS,
) {
    fun added(id: Int): Product? = added.find { it.id == id }

    fun applyTo(product: Product): Product = updated[product.id]?.let(product::edit) ?: product

    fun applyTo(filter: ProductFilter, page: ProductPage): ProductPage {
        val server = page.products
            .filterNot { it.id in deleted }
            .map { s -> updated[s.id]?.let { s.copy(title = it.title, price = it.price, category = it.category) } ?: s }
            // An edit can move a product to another category, so it leaves this one.
            .filter { filter.category == null || it.category == filter.category }
        // Your own products go at the top of the first page of every list they belong in.
        val mine = if (page.skip == 0) added.filter { it.matches(filter) }.map(Product::toSummary) else emptyList()
        return page.copy(products = mine + server, total = page.total + mine.size)
    }

    // Every change below returns a new ProductEdits; LocalStore.update saves it.
    fun add(product: Product) = copy(added = listOf(product) + added, nextId = nextId + 1)

    fun edit(id: Int, draft: ProductDraft) =
        if (isLocalProduct(id)) copy(added = added.map { if (it.id == id) it.edit(draft) else it })
        else copy(updated = updated + (id to draft))

    fun delete(id: Int) =
        if (isLocalProduct(id)) copy(added = added.filterNot { it.id == id })
        else copy(deleted = deleted + id, updated = updated - id)
}

internal fun Product.edit(draft: ProductDraft) =
    copy(title = draft.title, price = draft.price, description = draft.description, category = draft.category)

internal fun Product.toSummary() = ProductSummary(id, title, price, thumbnail, rating, category, brand, discountPercentage)

private fun Product.matches(filter: ProductFilter) =
    (filter.category == null || category == filter.category) &&
        (filter.query.isBlank() || title.contains(filter.query.trim(), ignoreCase = true))

internal val productEdits = localStore(QueryKeys.products.local, ProductEdits())
