package com.github.abappi19.kmp_query_example.feature.products.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.github.abappi19.kmp_query_example.core.designsystem.components.Chip
import com.github.abappi19.kmp_query_example.core.designsystem.components.ChipRow
import com.github.abappi19.kmp_query_example.core.designsystem.components.SearchField
import com.github.abappi19.kmp_query_example.feature.products.data.model.Category

@Composable
fun ProductFilters(
    searchText: String,
    onSearchChange: (String) -> Unit,
    categories: List<Category>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit,
) = Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SearchField(searchText, onSearchChange, "Search products")
    ChipRow {
        item { Chip("All", selectedCategory == null) { onCategorySelected(null) } }
        items(categories, key = { it.slug }) { category ->
            Chip(category.name, category.slug == selectedCategory) { onCategorySelected(category.slug) }
        }
    }
}
