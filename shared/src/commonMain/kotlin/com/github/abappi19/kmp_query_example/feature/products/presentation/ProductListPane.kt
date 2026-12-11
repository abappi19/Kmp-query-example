package com.github.abappi19.kmp_query_example.feature.products.presentation

import com.github.abappi19.kmp_query_example.core.query.rememberLoadMore
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberAddProduct
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductEditorDialog
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.collectState
import dev.axonpack.kmpquery.compose.rememberIsFetching
import dev.axonpack.kmpquery.compose.rememberIsMutating
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.HeaderAction
import com.github.abappi19.kmp_query_example.core.designsystem.components.ScreenHeader
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.MessageBox
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberCategories
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberProductFeed
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductCard
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListPane(viewModel: ProductsViewModel, notify: (String) -> Unit, selectedId: Int?, onOpen: (Int) -> Unit) {
    val client = LocalQueryClient.current
    val filter = viewModel.filter
    val categories = rememberCategories().state.data.orEmpty()
    val feed = rememberProductFeed(filter)
    // collectState() applies the placeholder: the previous filter's pages while this one loads.
    val state by feed.collectState()
    val loadingMore by feed.isFetchingNextPage.collectAsStateWithLifecycle()
    val products = remember(state.data) { state.data?.pages?.flatMap { it.products }.orEmpty() }
    val busy = rememberIsFetching(QueryKeys.products.all) + rememberIsMutating(QueryKeys.products.all) > 0
    val addProduct = rememberAddProduct()
    var adding by rememberSaveable { mutableStateOf(false) }

    if (adding) {
        ProductEditorDialog("New product", initial = null, categories, onDismiss = { adding = false }) { draft ->
            adding = false
            addProduct.mutate(draft, onSuccess = { notify("Added ${it.title}") }, onError = { notify("Couldn't add ${draft.title}") })
        }
    }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Products",
                subtitle = state.data?.pages?.firstOrNull()?.total?.let { "$it items" },
                actions = {
                    // Marks everything under "products" stale and refetches what's on screen. It
                    // spins while any products query is fetching or any product mutation is running.
                    HeaderAction(Icons.Filled.Refresh, "Refresh", busy = busy, onClick = { client.invalidateQueries(QueryKeys.products.all) })
                },
            ) {
                ProductFilters(
                    searchText = viewModel.searchText,
                    onSearchChange = viewModel::onSearchChange,
                    categories = categories,
                    selectedCategory = filter.category,
                    onCategorySelected = viewModel::onCategorySelected,
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Add product") },
            )
        },
    ) { padding ->
        when {
            products.isEmpty() && state.isError -> ErrorBox(state.error, feed::refetch, Modifier.padding(padding))
            products.isEmpty() && state.isSuccess -> MessageBox("Nothing matches that. Try another search.", Modifier.padding(padding))
            products.isEmpty() -> LoadingBox(Modifier.padding(padding))
            else -> PullToRefreshBox(
                // Pulling reloads every page we've loaded so far, in order.
                isRefreshing = state.isRefetching,
                onRefresh = feed::refetch,
                // Dim the old results while the new filter is still on its way.
                modifier = Modifier.padding(padding).fillMaxSize().alpha(if (state.isPlaceholderData) 0.5f else 1f),
            ) {
                val grid = rememberLazyGridState()
                val nearEnd by remember {
                    derivedStateOf {
                        val info = grid.layoutInfo
                        (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 6
                    }
                }
                // Load the next page a little before the user hits the bottom.
                val online = rememberLoadMore(feed, nearEnd, products.size)

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 170.dp),
                    state = grid,
                    // Extra room at the bottom so the last row isn't stuck under the Add button.
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductCard(product, selected = product.id == selectedId, onClick = { onOpen(product.id) })
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            when {
                                loadingMore -> CircularProgressIndicator()
                                !online && feed.hasNextPage ->
                                    Text("You're offline. More will load when you're back.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                state.isError && feed.hasNextPage -> TextButton(onClick = feed::fetchNextPage) {
                                    Text("Couldn't load more. Try again")
                                }
                                !feed.hasNextPage -> Text("That's everything")
                            }
                        }
                    }
                }
            }
        }
    }
}
