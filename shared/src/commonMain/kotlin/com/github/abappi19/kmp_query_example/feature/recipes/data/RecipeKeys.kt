package com.github.abappi19.kmp_query_example.feature.recipes.data

import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeSort
import dev.axonpack.kmpquery.KeyGroup
import dev.axonpack.kmpquery.QueryKey

class RecipeKeys(prefix: QueryKey) : KeyGroup(prefix) {
    val list by keyWith<RecipeSort>()   // ["recipes", "list", Rating]
    val search by keyWith<String>()     // ["recipes", "search", "pasta"]
    val detail by keyWith<Int>()        // ["recipes", "detail", id]

    // Prefixes for "every list" and "every search", used to look a recipe up in whatever is cached.
    val allLists = keyOf("list")
    val allSearches = keyOf("search")
}
