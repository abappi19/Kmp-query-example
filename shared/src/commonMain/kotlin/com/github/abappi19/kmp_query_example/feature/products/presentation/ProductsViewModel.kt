package com.github.abappi19.kmp_query_example.feature.products.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Only UI state lives here. The data itself comes from kmp-query, keyed by [filter].
class ProductsViewModel : ViewModel() {
    var searchText by mutableStateOf("")
        private set

    // What the grid is actually showing. Search typing reaches it after a short pause.
    var filter by mutableStateOf(ProductFilter())
        private set

    private var pendingSearch: Job? = null

    fun onSearchChange(text: String) {
        searchText = text
        pendingSearch?.cancel()
        pendingSearch = viewModelScope.launch {
            delay(350)
            filter = ProductFilter(query = text.trim())
        }
    }

    fun onCategorySelected(slug: String?) {
        pendingSearch?.cancel()
        searchText = ""
        filter = ProductFilter(category = slug)
    }
}
