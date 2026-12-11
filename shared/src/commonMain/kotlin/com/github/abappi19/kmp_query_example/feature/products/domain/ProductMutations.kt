package com.github.abappi19.kmp_query_example.feature.products.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.products.data.ProductApi
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import dev.axonpack.kmpquery.InfiniteData
import dev.axonpack.kmpquery.Mutation
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryKey
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.rememberMutation

internal typealias Feed = InfiniteData<ProductPage, Int>

data class ProductEdit(val id: Int, val draft: ProductDraft)

// Every write below is optimistic: the screen changes straight away, and if the request fails we
// put back exactly what was there before. This is what onMutate hands to onError as the context.
// The local edits are part of the snapshot too, so a failed write leaves no trace anywhere.
internal class Snapshot(val detail: Pair<QueryKey, Product?>?, val feeds: List<Pair<QueryKey, Feed?>>, val edits: ProductEdits? = null)

internal suspend fun QueryClient.snapshot(detailId: Int? = null) = Snapshot(
    detail = detailId?.let { QueryKeys.products.detail(it) }?.let { it to getQueryData<Product>(it) },
    feeds = getQueriesData<Feed>(QueryKeys.products.allFeeds),
    edits = productEdits.read(this),
)

internal suspend fun QueryClient.restore(context: Any?) {
    val snapshot = context as? Snapshot ?: return
    snapshot.detail?.let { (key, data) -> if (data != null) setQueryData(key, data) }
    snapshot.feeds.forEach { (key, data) -> if (data != null) setQueryData(key, data) }
    snapshot.edits?.let { before -> productEdits.update(this) { before } }
}

// Rewrites the product cards on every page of every cached feed (all, each category, each search).
internal fun QueryClient.editFeeds(queryKey: QueryKey = QueryKeys.products.allFeeds, edit: (List<ProductSummary>) -> List<ProductSummary>) =
    setQueriesData<Feed?>(queryKey) { feed -> feed?.copy(pages = feed.pages.map { it.copy(products = edit(it.products)) }) }

internal fun QueryClient.prepend(queryKey: QueryKey, product: ProductSummary) =
    setQueriesData<Feed?>(queryKey) { feed ->
        feed?.copy(pages = feed.pages.mapIndexed { i, page -> if (i == 0) page.copy(products = listOf(product) + page.products) else page })
    }

@Composable
fun rememberUpdateProduct(): Mutation<ProductEdit, Product> {
    val client = LocalQueryClient.current
    return rememberMutation({
        mutationKey = QueryKeys.products.all
        onMutate = { (id, draft) ->
            client.snapshot(id).also {
                client.getQueryData<Product>(QueryKeys.products.detail(id))?.let { current ->
                    client.setQueryData(
                        QueryKeys.products.detail(id),
                        current.copy(title = draft.title, price = draft.price, description = draft.description, category = draft.category),
                    )
                }
                client.editFeeds { list -> list.map { if (it.id == id) it.copy(title = draft.title, price = draft.price) else it } }
                // Remember it, so the next refetch doesn't bring back the server's old copy.
                productEdits.update(client) { it.edit(id, draft) }
            }
        }
        onSuccess = { saved, _, _ -> client.setQueryData(QueryKeys.products.detail(saved.id), saved) }
        onError = { _, _, context -> client.restore(context) }
    }) { (id, draft) ->
        // dummyjson has never heard of products you added, so those are only edited here.
        if (isLocalProduct(id)) productEdits.read(client).added(id) ?: error("Product $id is gone") else ProductApi.update(id, draft)
    }
}

@Composable
fun rememberDeleteProduct(): Mutation<Int, Product> {
    val client = LocalQueryClient.current
    return rememberMutation({
        mutationKey = QueryKeys.products.all
        onMutate = { id ->
            client.snapshot(id).also {
                client.editFeeds { list -> list.filterNot { it.id == id } }
                productEdits.update(client) { it.delete(id) }
            }
        }
        // Gone for good: drop the detail from memory and from disk.
        onSuccess = { _, id, _ -> client.removeQueries(QueryKeys.products.detail(id)) }
        onError = { _, _, context -> client.restore(context) }
    }) { id ->
        // Your own products were never on the server, so there's nothing to tell it.
        if (isLocalProduct(id)) {
            client.getQueryData<Product>(QueryKeys.products.detail(id)) ?: Product(id, title = "", description = "", category = "", price = 0.0)
        } else {
            ProductApi.delete(id)
        }
    }
}

private const val SAVING_ID = -1

@Composable
fun rememberAddProduct(): Mutation<ProductDraft, Product> {
    val client = LocalQueryClient.current
    val allProducts = QueryKeys.products.feed(ProductFilter())
    return rememberMutation({
        mutationKey = QueryKeys.products.all
        // Adds run one after another, so there's never more than one "saving" card on screen.
        scope = "add-product"
        onMutate = { draft ->
            client.snapshot().also {
                val saving = ProductSummary(SAVING_ID, "${draft.title} (saving…)", draft.price, thumbnail = "", category = draft.category)
                client.prepend(allProducts, saving)
            }
        }
        onSuccess = { created, draft, _ ->
            // dummyjson hands out the same id for every add and then forgets the product. Give it
            // an id of its own and keep it in the local edits, so it survives refetches and restarts.
            var mine = created
            productEdits.update(client) { edits -> edits.add(created.copy(id = edits.nextId).also { mine = it }) }
            client.setQueryData(QueryKeys.products.detail(mine.id), mine)
            client.editFeeds { list -> list.filterNot { it.id == SAVING_ID } }
            client.prepend(allProducts, mine.toSummary())
            client.prepend(QueryKeys.products.feed(ProductFilter(category = draft.category)), mine.toSummary())
        }
        onError = { _, _, context -> client.restore(context) }
    }) { draft -> ProductApi.add(draft) }
}
