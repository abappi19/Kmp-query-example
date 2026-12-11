package com.github.abappi19.kmp_query_example.feature.users.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.abappi19.kmp_query_example.core.designsystem.components.ListDetail

@Composable
fun UsersScreen(viewModel: UsersViewModel = viewModel { UsersViewModel() }) = ListDetail<Int>(
    emptyDetailText = "Pick someone to see their profile",
    list = { selected, open -> UserListPane(viewModel, selected, open) },
    detail = { id, showBack, back -> UserDetailPane(id, showBack, back) },
)
