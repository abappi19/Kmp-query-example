package com.github.abappi19.kmp_query_example.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable data object ProductsRoute
@Serializable data object UsersRoute
@Serializable data object PostsRoute
@Serializable data object RecipesRoute
@Serializable data object CacheRoute

enum class TopLevelDestination(val label: String, val icon: ImageVector, val route: Any) {
    Products("Products", Icons.Filled.ShoppingCart, ProductsRoute),
    Users("Users", Icons.Filled.Person, UsersRoute),
    Posts("Posts", Icons.AutoMirrored.Filled.List, PostsRoute),
    Recipes("Recipes", Icons.Filled.Favorite, RecipesRoute),
    Cache("Cache", Icons.Filled.Build, CacheRoute),
}
