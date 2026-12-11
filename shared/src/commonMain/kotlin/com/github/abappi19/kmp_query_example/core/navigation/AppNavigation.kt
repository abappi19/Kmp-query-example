package com.github.abappi19.kmp_query_example.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import com.github.abappi19.kmp_query_example.feature.cache.presentation.CacheScreen
import com.github.abappi19.kmp_query_example.feature.posts.presentation.PostsScreen
import com.github.abappi19.kmp_query_example.feature.products.presentation.ProductsScreen
import com.github.abappi19.kmp_query_example.feature.recipes.presentation.RecipesScreen
import com.github.abappi19.kmp_query_example.feature.users.presentation.UsersScreen

// Phones get a short bottom bar, tablets a slim rail, and large windows (desktop, a big browser
// window, a tablet in landscape) an expanded rail with labels next to the icons.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination

    val adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
    val type = if (adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND)) {
        NavigationSuiteType.WideNavigationRailExpanded
    } else {
        NavigationSuiteScaffoldDefaults.navigationSuiteType(adaptiveInfo)
    }
    val rail = type == NavigationSuiteType.WideNavigationRailExpanded || type == NavigationSuiteType.WideNavigationRailCollapsed
    // With a rail, the screens float as rounded panes on a tinted backdrop; on phones they fill the screen.
    val backdrop = if (rail) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface

    NavigationSuiteScaffold(
        navigationSuiteType = type,
        containerColor = backdrop,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            wideNavigationRailColors = WideNavigationRailDefaults.colors(containerColor = backdrop),
        ),
        navigationItemVerticalArrangement = Arrangement.spacedBy(4.dp),
        primaryActionContent = { if (rail) Brand(expanded = type == NavigationSuiteType.WideNavigationRailExpanded) },
        navigationItems = {
            TopLevelDestination.entries.forEach { destination ->
                val selected = current?.hierarchy?.any { it.hasRoute(destination.route::class) } == true
                val open = {
                    navController.navigate(destination.route) {
                        // Each tab keeps its own back stack and scroll position.
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
                if (type == NavigationSuiteType.WideNavigationRailExpanded) {
                    // Wide windows get a proper sidebar: full-width rows with the label next to the icon.
                    NavigationDrawerItem(
                        selected = selected,
                        onClick = open,
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) },
                        modifier = Modifier.width(SIDEBAR_WIDTH).padding(horizontal = 12.dp),
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = backdrop),
                    )
                } else {
                    NavigationSuiteItem(
                        navigationSuiteType = type,
                        selected = selected,
                        onClick = open,
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) {
        // Slide toward the tab you picked: sideways along the bottom bar, up or down along the sidebar.
        val vertical = rail
        NavHost(
            navController,
            startDestination = ProductsRoute,
            enterTransition = { slideIntoContainer(tabDirection(initialState, targetState, vertical)) + fadeIn() },
            exitTransition = { slideOutOfContainer(tabDirection(initialState, targetState, vertical)) + fadeOut() },
            popEnterTransition = { slideIntoContainer(tabDirection(initialState, targetState, vertical)) + fadeIn() },
            popExitTransition = { slideOutOfContainer(tabDirection(initialState, targetState, vertical)) + fadeOut() },
        ) {
            composable<ProductsRoute> { ProductsScreen() }
            composable<UsersRoute> { UsersScreen() }
            composable<PostsRoute> { PostsScreen() }
            composable<RecipesRoute> { RecipesScreen() }
            composable<CacheRoute> { CacheScreen() }
        }
    }
}

private fun NavBackStackEntry.tabIndex(): Int =
    TopLevelDestination.entries.indexOfFirst { tab -> destination.hierarchy.any { it.hasRoute(tab.route::class) } }

// Moving to a tab further along (right in the bottom bar, lower in the sidebar) pushes the
// screens left (or up); moving back pushes them the other way.
private fun tabDirection(from: NavBackStackEntry, to: NavBackStackEntry, vertical: Boolean): SlideDirection {
    val forward = to.tabIndex() >= from.tabIndex()
    return when {
        vertical && forward -> SlideDirection.Up
        vertical -> SlideDirection.Down
        forward -> SlideDirection.Left
        else -> SlideDirection.Right
    }
}

private val SIDEBAR_WIDTH = 248.dp

@Composable
private fun Brand(expanded: Boolean) = Row(
    Modifier.padding(start = if (expanded) 20.dp else 28.dp, top = 12.dp, bottom = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Box(
        Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("Q", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
    }
    if (expanded) {
        Column {
            Text("KMP Query", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("dummyjson showcase", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
