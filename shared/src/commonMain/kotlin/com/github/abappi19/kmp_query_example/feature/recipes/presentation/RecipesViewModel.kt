package com.github.abappi19.kmp_query_example.feature.recipes.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeSort
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RecipesViewModel : ViewModel() {
    var sort by mutableStateOf(RecipeSort.Rating)

    var searchText by mutableStateOf("")
        private set

    // What we actually search for, a moment after typing stops.
    var search by mutableStateOf("")
        private set

    private var pending: Job? = null

    fun onSearchChange(text: String) {
        searchText = text
        pending?.cancel()
        pending = viewModelScope.launch {
            delay(350)
            search = text.trim()
        }
    }
}
