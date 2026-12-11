package com.github.abappi19.kmp_query_example.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.github.abappi19.kmp_query_example.feature.posts.presentation.PostsScreen
import com.github.abappi19.kmp_query_example.feature.products.presentation.ProductsScreen
import com.github.abappi19.kmp_query_example.feature.users.presentation.UsersScreen

// NavigationSuiteScaffold picks a bottom bar, a rail or a drawer from the window size,
// so the same code covers phones, foldables, tablets, desktop and the browser.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                item(
                    selected = current?.hierarchy?.any { it.hasRoute(destination.route::class) } == true,
                    onClick = {
                        navController.navigate(destination.route) {
                            // Each tab keeps its own back stack and scroll position.
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(destination.icon, contentDescription = null) },
                    label = { Text(destination.label) },
                )
            }
        },
    ) {
        NavHost(navController, startDestination = ProductsRoute) {
            composable<ProductsRoute> { ProductsScreen() }
            composable<UsersRoute> { UsersScreen() }
            composable<PostsRoute> { PostsScreen() }
            composable<RecipesRoute> { ComingSoon("Recipes") }
        }
    }
}

// Stand-in until each feature lands.
@Composable
private fun ComingSoon(name: String) = Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Text("$name is on its way")
}
