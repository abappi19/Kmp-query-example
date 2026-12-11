package com.github.abappi19.kmp_query_example.feature.posts.presentation

import androidx.compose.runtime.Composable
import com.github.abappi19.kmp_query_example.core.designsystem.components.ListDetail

@Composable
fun PostsScreen() = ListDetail<Int>(
    emptyDetailText = "Pick a post to read it",
    list = { selected, open -> PostListPane(selected, open) },
    detail = { id, showBack, back -> PostDetailPane(id, showBack, back) },
)
