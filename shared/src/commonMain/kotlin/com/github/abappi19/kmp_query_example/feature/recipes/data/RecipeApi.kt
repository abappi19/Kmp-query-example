package com.github.abappi19.kmp_query_example.feature.recipes.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.Recipe
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeList
import com.github.abappi19.kmp_query_example.feature.recipes.data.model.RecipeSort
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

object RecipeApi {
    // There are only 50 recipes, so limit=0 ("everything") in one request is simpler than paging.
    suspend fun all(sort: RecipeSort): RecipeList = httpClient.get("recipes") {
        parameter("limit", 0)
        parameter("sortBy", sort.field)
        parameter("order", sort.order)
    }.body()

    suspend fun search(query: String): RecipeList = httpClient.get("recipes/search") { parameter("q", query) }.body()

    suspend fun recipe(id: Int): Recipe = httpClient.get("recipes/$id").body()
}
