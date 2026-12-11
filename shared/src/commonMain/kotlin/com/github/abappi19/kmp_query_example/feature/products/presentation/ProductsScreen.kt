package com.github.abappi19.kmp_query_example.feature.products.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.abappi19.kmp_query_example.core.designsystem.components.ListDetail
import kotlinx.coroutines.launch

@Composable
fun ProductsScreen(viewModel: ProductsViewModel = viewModel { ProductsViewModel() }) {
    val scope = rememberCoroutineScope()
    // One snackbar for both panes, so a message survives the detail closing (e.g. after a delete).
    val snackbar = remember { SnackbarHostState() }
    val notify: (String) -> Unit = { message -> scope.launch { snackbar.showSnackbar(message) } }

    Box {
        ListDetail<Int>(
            emptyDetailText = "Pick a product to see the details",
            list = { selected, open -> ProductListPane(viewModel, notify, selected, open) },
            detail = { id, showBack, back -> ProductDetailPane(id, showBack, back, notify) },
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}
