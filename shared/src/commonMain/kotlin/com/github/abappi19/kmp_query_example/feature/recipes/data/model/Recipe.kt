package com.github.abappi19.kmp_query_example.feature.recipes.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecipeList(val recipes: List<Recipe>, val total: Int)

@Serializable
data class Recipe(
    val id: Int,
    val name: String,
    val image: String,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 0,
    val difficulty: String = "",
    val cuisine: String = "",
    val caloriesPerServing: Int = 0,
    val tags: List<String> = emptyList(),
    val mealType: List<String> = emptyList(),
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
) {
    val totalMinutes get() = prepTimeMinutes + cookTimeMinutes
}

enum class RecipeSort(val label: String, val field: String, val order: String) {
    Name("A–Z", "name", "asc"),
    Rating("Top rated", "rating", "desc"),
    Quickest("Quickest", "cookTimeMinutes", "asc"),
}
