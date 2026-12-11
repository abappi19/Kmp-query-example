package com.github.abappi19.kmp_query_example.feature.recipes.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.abappi19.kmp_query_example.core.designsystem.components.ListDetail

@Composable
fun RecipesScreen(viewModel: RecipesViewModel = viewModel { RecipesViewModel() }) = ListDetail<Int>(
    emptyDetailText = "Pick a recipe, or let us surprise you",
    list = { selected, open -> RecipeListPane(viewModel, selected, open) },
    detail = { id, showBack, back -> RecipeDetailPane(id, showBack, back) },
)
