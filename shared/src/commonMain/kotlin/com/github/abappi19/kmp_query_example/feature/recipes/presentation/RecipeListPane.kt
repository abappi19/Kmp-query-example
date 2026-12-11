package com.github.abappi19.kmp_query_example.feature.recipes.presentation

import com.github.abappi19.kmp_query_example.core.designsystem.components.selectableCardColors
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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

@OptIn(ExperimentalMaterial3Api::class)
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
            Column {
                TopAppBar(
                    title = { Text("Recipes") },
                    actions = {
                        // fetchQuery outside composition: wait for a random recipe (or reuse a cached
                        // one), then open it. The button spins while that happens.
                        if (surprising) {
                            CircularProgressIndicator(Modifier.padding(horizontal = 16.dp).size(20.dp), strokeWidth = 2.dp)
                        } else {
                            TextButton(onClick = {
                                scope.launch {
                                    surprising = true
                                    runCatching { client.fetchRecipe(Random.nextInt(1, 51)) }.onSuccess { onOpen(it.id) }
                                    surprising = false
                                }
                            }) { Text("Surprise me") }
                        }
                    },
                )
                OutlinedTextField(
                    value = viewModel.searchText,
                    onValueChange = viewModel::onSearchChange,
                    placeholder = { Text("Search recipes") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (searching) IconButton(onClick = { viewModel.onSearchChange("") }) { Icon(Icons.Filled.Clear, "Clear search") }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                )
                if (!searching) {
                    ChipRow(Modifier.padding(vertical = 12.dp)) {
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
                columns = GridCells.Adaptive(minSize = 220.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding).alpha(if (state.isPlaceholderData) 0.5f else 1f),
            ) {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeCard(recipe, selected = recipe.id == selectedId, onClick = { onOpen(recipe.id) })
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe, selected: Boolean, onClick: () -> Unit) = Card(
    onClick = onClick,
    colors = selectableCardColors(selected),
        elevation = flatCardElevation(),
) {
    AsyncImage(
        recipe.image,
        recipe.name,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxWidth().aspectRatio(4f / 3f).background(MaterialTheme.colorScheme.surfaceVariant),
    )
    Column(Modifier.padding(12.dp)) {
        Text(recipe.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            "★ ${formatRating(recipe.rating)} · ${recipe.totalMinutes} min · ${recipe.cuisine}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
