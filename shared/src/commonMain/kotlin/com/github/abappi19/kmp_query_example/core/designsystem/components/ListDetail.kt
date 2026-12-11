package com.github.abappi19.kmp_query_example.core.designsystem.components

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

/**
 * The adaptive list/detail layout every feature uses. On a phone you see the list, then the detail
 * on top of it. On a tablet, desktop or wide browser window both panes sit side by side.
 * System back (Android back, Esc on desktop, browser back) closes the detail first.
 *
 * [Id] is what identifies the selected item, usually an Int, and it needs to be saveable.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun <Id : Any> ListDetail(
    emptyDetailText: String,
    list: @Composable (selected: Id?, open: (Id) -> Unit) -> Unit,
    detail: @Composable (selected: Id, showBack: Boolean, back: () -> Unit) -> Unit,
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<Id>()
    val scope = rememberCoroutineScope()
    val selected = navigator.currentDestination?.contentKey
    val back: () -> Unit = { scope.launch { navigator.navigateBack() } }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = navigator.canNavigateBack(),
        onBackCompleted = back,
    )

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane {
                list(selected) { id -> scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id) } }
            }
        },
        detailPane = {
            AnimatedPane {
                if (selected == null) {
                    MessageBox(emptyDetailText)
                } else {
                    // Only show a back arrow when the list isn't visible next to the detail.
                    detail(selected, navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden, back)
                }
            }
        },
    )
}
