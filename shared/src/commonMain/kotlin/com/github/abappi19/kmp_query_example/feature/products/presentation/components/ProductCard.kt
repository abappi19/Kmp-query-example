package com.github.abappi19.kmp_query_example.feature.products.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.formatPrice
import com.github.abappi19.kmp_query_example.core.designsystem.formatRating
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import com.github.abappi19.kmp_query_example.feature.products.domain.prefetchProduct
import dev.axonpack.kmpquery.compose.LocalQueryClient
import kotlinx.coroutines.flow.filter

@Composable
fun ProductCard(product: ProductSummary, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val client = LocalQueryClient.current
    val interactions = remember { MutableInteractionSource() }

    // Start loading the detail as soon as the pointer hovers (desktop, web) or a finger goes down
    // (touch). By the time the click lands the data is usually already in the cache.
    LaunchedEffect(interactions, product.id) {
        if (product.id < 0) return@LaunchedEffect // still being saved, there's nothing to fetch yet
        interactions.interactions
            .filter { it is HoverInteraction.Enter || it is PressInteraction.Press }
            .collect { client.prefetchProduct(product.id) }
    }

    Card(
        onClick = onClick,
        enabled = product.id >= 0,
        interactionSource = interactions,
        modifier = modifier.hoverable(interactions),
        colors = if (selected) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            CardDefaults.cardColors()
        },
    ) {
        AsyncImage(
            model = product.thumbnail,
            contentDescription = product.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Column(Modifier.padding(12.dp)) {
            Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(formatPrice(product.price), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("★ ${formatRating(product.rating)}", style = MaterialTheme.typography.labelMedium)
        }
    }
}
