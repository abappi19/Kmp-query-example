package com.github.abappi19.kmp_query_example.feature.products.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.github.abappi19.kmp_query_example.core.designsystem.components.MessageBox
import kotlinx.coroutines.launch

// On a phone you see the list, then the detail on top of it. On a tablet, desktop or a wide
// browser window both panes sit side by side.
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ProductsScreen(viewModel: ProductsViewModel = viewModel { ProductsViewModel() }) {
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()
    val selectedId = navigator.currentDestination?.contentKey
    // One snackbar for both panes, so a message survives the detail closing (e.g. after a delete).
    val snackbar = remember { SnackbarHostState() }
    val notify: (String) -> Unit = { message -> scope.launch { snackbar.showSnackbar(message) } }

    // System back (Android back, Esc on desktop, browser back) closes the detail first.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = navigator.canNavigateBack(),
        onBackCompleted = { scope.launch { navigator.navigateBack() } },
    )

    Box {
        ListDetailPaneScaffold(
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                AnimatedPane {
                    ProductListPane(
                        viewModel = viewModel,
                        notify = notify,
                        selectedId = selectedId,
                        onOpen = { id -> scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id) } },
                    )
                }
            },
            detailPane = {
                AnimatedPane {
                    if (selectedId == null) {
                        MessageBox("Pick a product to see the details")
                    } else {
                        ProductDetailPane(
                            id = selectedId,
                            // Only show a back arrow when the list isn't visible next to us.
                            showBack = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden,
                            onBack = { scope.launch { navigator.navigateBack() } },
                            notify = notify,
                        )
                    }
                }
            },
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}
