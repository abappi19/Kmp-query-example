package com.github.abappi19.kmp_query_example.feature.recipes.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.SearchField
import com.github.abappi19.kmp_query_example.core.designsystem.components.ScreenHeader
import com.github.abappi19.kmp_query_example.core.designsystem.components.HeaderAction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import com.github.abappi19.kmp_query_example.core.designsystem.components.flatCardElevation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.Chip
import com.github.abappi19.kmp_query_example.core.designsystem.components.ChipRow
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.MessageBox
import com.github.abappi19.kmp_query_example.core.designsystem.formatRating
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.Recipe
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeSort
import com.github.abappi19.kmp_query_example.feature.recipes.domain.MIN_SEARCH_LENGTH
import com.github.abappi19.kmp_query_example.feature.recipes.domain.fetchRecipe
import com.github.abappi19.kmp_query_example.feature.recipes.domain.rememberRecipeSearch
import com.github.abappi19.kmp_query_example.feature.recipes.domain.rememberRecipes
import dev.axonpack.kmpquery.compose.LocalQueryClient
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun RecipeListPane(viewModel: RecipesViewModel, selectedId: Int?, onOpen: (Int) -> Unit) {
    val client = LocalQueryClient.current
    val scope = rememberCoroutineScope()
    var surprising by remember { mutableStateOf(false) }

    val searching = viewModel.searchText.isNotEmpty()
    // Only one of these is composed at a time: the search when there's text, the sorted list otherwise.
    val result = if (searching) rememberRecipeSearch(viewModel.search) else rememberRecipes(viewModel.sort)
    val state = result.state

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "Recipes",
                subtitle = state.data?.recipes?.size?.let { if (searching) "$it results" else "$it recipes" },
                actions = {
                    // fetchQuery outside composition: wait for a random recipe (or reuse a cached
                    // one), then open it. The button spins while that happens.
                    HeaderAction(Icons.Filled.Star, "Surprise me", busy = surprising, onClick = {
                        if (!surprising) {
                            scope.launch {
                                surprising = true
                                runCatching { client.fetchRecipe(Random.nextInt(1, 51)) }.onSuccess { onOpen(it.id) }
                                surprising = false
                            }
                        }
                    })
                },
            ) {
                SearchField(viewModel.searchText, viewModel::onSearchChange, "Search recipes")
                if (!searching) {
                    ChipRow {
                        items(RecipeSort.entries) { sort ->
                            Chip(sort.label, viewModel.sort == sort) { viewModel.sort = sort }
                        }
                    }
                }
            }
        },
    ) { padding ->
        val recipes = state.data?.recipes
        when {
            searching && viewModel.searchText.trim().length < MIN_SEARCH_LENGTH ->
                MessageBox("Keep typing, we search from $MIN_SEARCH_LENGTH letters", Modifier.padding(padding))
            recipes == null && state.isError -> ErrorBox(state.error, result.refetch, Modifier.padding(padding))
            recipes == null -> LoadingBox(Modifier.padding(padding))
            recipes.isEmpty() -> MessageBox("No recipes match that", Modifier.padding(padding))
            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.padding(padding).alpha(if (state.isPlaceholderData) 0.5f else 1f),
            ) {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeCard(recipe, selected = recipe.id == selectedId, onClick = { onOpen(recipe.id) })
                }
            }
        }
    }
}

// Same shape as the product tiles: the photo on its own rounded tile with a rating pill on it,
// and the text underneath. The selected recipe gets an accent outline.
@Composable
private fun RecipeCard(recipe: Recipe, selected: Boolean, onClick: () -> Unit) {
    val tile = RoundedCornerShape(20.dp)
    Card(
        onClick = onClick,
        shape = tile,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = flatCardElevation(),
    ) {
        Box {
            AsyncImage(
                recipe.image,
                recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                    .clip(tile)
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .then(if (selected) Modifier.border(BorderStroke(3.dp, MaterialTheme.colorScheme.primary), tile) else Modifier),
            )
            Text(
                "★ ${formatRating(recipe.rating)}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Column(Modifier.padding(horizontal = 4.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOf(recipe.cuisine, "${recipe.totalMinutes} min", recipe.difficulty).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
