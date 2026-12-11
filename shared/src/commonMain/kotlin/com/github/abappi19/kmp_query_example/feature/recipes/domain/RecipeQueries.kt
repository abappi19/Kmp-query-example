package com.github.abappi19.kmp_query_example.feature.recipes.domain

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.feature.recipes.data.RecipeApi
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.Recipe
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeList
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeSort
import dev.axonpack.kmpquery.QueryClient
import dev.axonpack.kmpquery.QueryOptions
import dev.axonpack.kmpquery.compose.LocalQueryClient
import dev.axonpack.kmpquery.compose.QueryResult
import dev.axonpack.kmpquery.compose.rememberQuery
import dev.axonpack.kmpquery.keepPreviousData
import dev.axonpack.kmpquery.persist
import kotlin.time.Duration.Companion.minutes

const val MIN_SEARCH_LENGTH = 2

// Each sort order is its own cached list. keepPreviousData keeps the old order on screen
// while the new one loads.
@Composable
fun rememberRecipes(sort: RecipeSort): QueryResult<RecipeList> = rememberQuery(
    QueryKeys.recipes.list(sort),
    {
        staleTime = 10.minutes
        persist<RecipeList>()
        placeholderData = keepPreviousData
    },
) { RecipeApi.all(sort) }

// The query exists from the first letter you type, but it's disabled until there are enough
// letters to be worth a request.
@Composable
fun rememberRecipeSearch(query: String): QueryResult<RecipeList> = rememberQuery(
    QueryKeys.recipes.search(query),
    {
        enabled = query.length >= MIN_SEARCH_LENGTH
        placeholderData = keepPreviousData
    },
) { RecipeApi.search(query) }

private val detailOptions: QueryOptions.() -> Unit = { persist<Recipe>() }

// Lists and search results already carry the full recipe, so the detail starts from whichever
// cached copy it can find instead of waiting on the network.
@Composable
fun rememberRecipe(id: Int): QueryResult<Recipe> {
    val client = LocalQueryClient.current
    return rememberQuery(
        QueryKeys.recipes.detail(id),
        {
            detailOptions()
            initialData = { client.findCachedRecipe(id) }
        },
    ) { RecipeApi.recipe(id) }
}

private fun QueryClient.findCachedRecipe(id: Int): Recipe? =
    (getQueriesData<RecipeList>(QueryKeys.recipes.allLists) + getQueriesData<RecipeList>(QueryKeys.recipes.allSearches))
        .firstNotNullOfOrNull { (_, list) -> list?.recipes?.find { it.id == id } }

// For code that isn't a composable: fetch (or reuse the cached) recipe and hand it back, or throw.
suspend fun QueryClient.fetchRecipe(id: Int): Recipe =
    fetchQuery(QueryKeys.recipes.detail(id), detailOptions) { RecipeApi.recipe(id) }
