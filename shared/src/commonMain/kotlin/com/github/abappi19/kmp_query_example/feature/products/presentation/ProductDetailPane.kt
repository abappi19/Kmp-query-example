package com.github.abappi19.kmp_query_example.feature.products.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft
import com.github.abappi19.kmp_query_example.feature.products.domain.ProductEdit
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberCategories
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberDeleteProduct
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberUpdateProduct
import com.github.abappi19.kmp_query_example.feature.products.presentation.components.ProductEditorDialog
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.formatPrice
import com.github.abappi19.kmp_query_example.core.designsystem.formatRating
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.domain.rememberProduct

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailPane(id: Int, showBack: Boolean, onBack: () -> Unit, notify: (String) -> Unit) {
    val result = rememberProduct(id)
    val state = result.state
    val product = state.data
    val categories = rememberCategories().state.data.orEmpty()
    val update = rememberUpdateProduct()
    val delete = rememberDeleteProduct()
    var editing by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    if (editing && product != null) {
        ProductEditorDialog("Edit product", product.toDraft(), categories, onDismiss = { editing = false }) { draft ->
            editing = false
            update.mutate(ProductEdit(id, draft), onError = { notify("Couldn't save, so we put the old details back") })
        }
    }
    if (confirmDelete && product != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${product.title}?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    // Optimistic: the card disappears and we leave right away. If the request
                    // fails, the card comes back and we say so.
                    delete.mutate(id, onSuccess = { notify("Deleted ${product.title}") }, onError = { notify("Couldn't delete ${product.title}") })
                    onBack()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product?.title.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (showBack) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                actions = {
                    if (product != null) {
                        IconButton(onClick = { editing = true }) { Icon(Icons.Filled.Edit, "Edit") }
                        IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, "Delete") }
                    }
                },
            )
        },
    ) { padding ->
        when {
            product != null -> Column(Modifier.padding(padding)) {
                // Cached data is on screen; this thin bar just says a background refresh is running.
                if (state.isRefetching) LinearProgressIndicator(Modifier.fillMaxWidth())
                ProductDetails(product)
            }
            state.isError -> ErrorBox(state.error, result.refetch, Modifier.padding(padding))
            else -> LoadingBox(Modifier.padding(padding))
        }
    }
}

private fun Product.toDraft() = ProductDraft(title, price, description, category)

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun ProductDetails(product: Product) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            val images = product.images.ifEmpty { listOf(product.thumbnail) }
            val pager = rememberPagerState { images.size }
            HorizontalPager(pager, Modifier.fillMaxWidth().height(320.dp).background(MaterialTheme.colorScheme.surfaceVariant)) { page ->
                AsyncImage(images[page], product.title, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().height(320.dp))
            }
        }
        item {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(product.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    listOfNotNull(product.brand, product.category).joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(formatPrice(product.price), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    if (product.discountPercentage > 0) {
                        Text("-${formatRating(product.discountPercentage)}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
                Text("★ ${formatRating(product.rating)} · ${product.availabilityStatus ?: "${product.stock} in stock"}")
                Text(product.description, style = MaterialTheme.typography.bodyLarge)
                if (product.tags.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        product.tags.forEach { AssistChip(onClick = {}, label = { Text(it) }, elevation = null) }
                    }
                }
                listOfNotNull(product.shippingInformation, product.warrantyInformation, product.returnPolicy).forEach {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (product.reviews.isNotEmpty()) {
            item { Text("Reviews", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp)) }
            items(product.reviews) { review ->
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text("${"★".repeat(review.rating)} ${review.reviewerName}", style = MaterialTheme.typography.labelLarge)
                    Text(review.comment, style = MaterialTheme.typography.bodyMedium)
                }
                HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}
