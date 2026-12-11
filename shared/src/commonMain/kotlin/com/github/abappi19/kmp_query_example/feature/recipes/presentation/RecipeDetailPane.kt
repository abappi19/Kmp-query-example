package com.github.abappi19.kmp_query_example.feature.recipes.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.abappi19.kmp_query_example.core.designsystem.components.ErrorBox
import com.github.abappi19.kmp_query_example.core.designsystem.components.LoadingBox
import com.github.abappi19.kmp_query_example.core.designsystem.formatRating
import com.github.abappi19.kmp_query_example.feature.recipes.domain.rememberRecipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailPane(id: Int, showBack: Boolean, onBack: () -> Unit) {
    val result = rememberRecipe(id)
    val recipe = result.state.data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (showBack) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
            )
        },
    ) { padding ->
        when {
            recipe == null && result.state.isError -> ErrorBox(result.state.error, result.refetch, Modifier.padding(padding))
            recipe == null -> LoadingBox(Modifier.padding(padding))
            else -> LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    AsyncImage(
                        recipe.image,
                        recipe.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(280.dp).background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                }
                item {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(recipe.name, style = MaterialTheme.typography.headlineSmall)
                        Text("${recipe.cuisine} · ${recipe.difficulty} · ${recipe.mealType.joinToString()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("★ ${formatRating(recipe.rating)} (${recipe.reviewCount} reviews)")
                        Text("${recipe.prepTimeMinutes} min prep · ${recipe.cookTimeMinutes} min cook · serves ${recipe.servings} · ${recipe.caloriesPerServing} kcal each")
                    }
                }
                item { Heading("Ingredients") }
                items(recipe.ingredients) { Text("•  $it", Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) }
                item { Heading("Method") }
                itemsIndexed(recipe.instructions) { i, step ->
                    Text("${i + 1}.  $step", Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun Heading(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp))
