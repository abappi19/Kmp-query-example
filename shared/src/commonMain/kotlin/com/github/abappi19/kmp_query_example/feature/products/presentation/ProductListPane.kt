package com.github.abappi19.kmp_query_example.feature.products.presentation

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.MessageBox
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberCategories
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberProductFeed
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductCard
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListPane(viewModel: ProductsViewModel, selectedId: Int?, onOpen: (Int) -> Unit) {
    val filter = viewModel.filter
    val categories = rememberCategories().state.data.orEmpty()
    val feed = rememberProductFeed(filter)
    val state by feed.state.collectAsStateWithLifecycle()
    val loadingMore by feed.isFetchingNextPage.collectAsStateWithLifecycle()
    val products = remember(state.data) { state.data?.pages?.flatMap { it.products }.orEmpty() }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("Products") })
                ProductFilters(
                    searchText = viewModel.searchText,
                    onSearchChange = viewModel::onSearchChange,
                    categories = categories,
                    selectedCategory = filter.category,
                    onCategorySelected = viewModel::onCategorySelected,
                )
            }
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
                modifier = Modifier.padding(padding).fillMaxSize(),
            ) {
                val grid = rememberLazyGridState()
                val nearEnd by remember {
                    derivedStateOf {
                        val info = grid.layoutInfo
                        (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 6
                    }
                }
                // Load the next page a little before the user hits the bottom.
                LaunchedEffect(nearEnd, products.size) {
                    if (nearEnd && feed.hasNextPage) feed.fetchNextPage()
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 170.dp),
                    state = grid,
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductCard(product, selected = product.id == selectedId, onClick = { onOpen(product.id) })
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            when {
                                loadingMore -> CircularProgressIndicator()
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
