package com.github.abappi19.kmp_query_example.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.window.core.layout.WindowSizeClass
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

/**
 * The adaptive list/detail layout every feature uses. On a phone you see the list, then the detail
 * on top of it. On a tablet, desktop or wide browser window both panes sit side by side as rounded
 * cards. System back (Android back, Esc on desktop, browser back) closes the detail first.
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
    // Two panes only once there's room for both to breathe. Below the large width class the
    // detail would be a sliver, so tablets show one pane at a time.
    val adaptiveInfo = currentWindowAdaptiveInfo(supportLargeAndXLargeWidth = true)
    val roomForTwo = adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_LARGE_LOWER_BOUND)
    val navigator = rememberListDetailPaneScaffoldNavigator<Id>(
        scaffoldDirective = calculatePaneScaffoldDirective(adaptiveInfo).copy(
            maxHorizontalPartitions = if (roomForTwo) 2 else 1,
            horizontalPartitionSpacerSize = 12.dp,
        ),
    )
    val scope = rememberCoroutineScope()
    val selected = navigator.currentDestination?.contentKey
    val back: () -> Unit = { scope.launch { navigator.navigateBack() } }
    val twoPane = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded &&
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = navigator.canNavigateBack(),
        onBackCompleted = back,
    )

    // Side by side, each pane is its own rounded card with a little breathing room around it.
    @Composable
    fun Pane(end: Boolean, content: @Composable () -> Unit) = Box(
        if (twoPane) {
            Modifier.fillMaxSize()
                .padding(top = 12.dp, bottom = 12.dp, end = if (end) 12.dp else 0.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
        } else {
            Modifier.fillMaxSize()
        },
    ) { content() }

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane(Modifier.preferredWidth(440.dp)) {
                Pane(end = false) {
                    list(selected) { id -> scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id) } }
                }
            }
        },
        detailPane = {
            AnimatedPane {
                Pane(end = true) {
                    if (selected == null) {
                        MessageBox(emptyDetailText)
                    } else {
                        // Only show a back arrow when the list isn't visible next to the detail.
                        detail(selected, navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden, back)
                    }
                }
            }
        },
    )
}
