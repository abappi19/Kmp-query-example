package com.github.abappi19.kmp_query_example.feature.products.presentation.components

import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.formatPrice
import com.github.abappi19.kmp_query_example.core.designsystem.formatRating
import com.github.abappi19.kmp_query_example.core.query.rememberPrefetchOnIntent
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductSummary
import com.github.abappi19.kmp_query_example.feature.products.domain.prefetchProduct
import dev.axonpack.kmpquery.compose.LocalQueryClient

// Shop-style tile: the photo sits on its own soft tile, with the text underneath rather than in
// a box. The selected product gets an accent outline around its photo.
@Composable
fun ProductCard(product: ProductSummary, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val client = LocalQueryClient.current
    // A negative id is the "saving" card from an optimistic add, so there's nothing to fetch yet.
    val saved = product.id >= 0
    val interactions = rememberPrefetchOnIntent(product.id, enabled = saved) { client.prefetchProduct(product.id) }
    val tile = RoundedCornerShape(20.dp)

    Card(
        onClick = onClick,
        enabled = saved,
        interactionSource = interactions,
        modifier = modifier.hoverable(interactions),
        shape = tile,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent),
        elevation = flatCardElevation(),
    ) {
        AsyncImage(
            model = product.thumbnail,
            contentDescription = product.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                .clip(tile)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .then(if (selected) Modifier.border(BorderStroke(2.dp, MaterialTheme.colorScheme.primary), tile) else Modifier)
                .padding(12.dp),
        )
        Column(Modifier.padding(horizontal = 4.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                product.category.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    formatPrice(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Text("★ ${formatRating(product.rating)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
