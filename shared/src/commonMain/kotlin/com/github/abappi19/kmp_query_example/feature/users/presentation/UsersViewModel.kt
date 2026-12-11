package com.github.abappi19.kmp_query_example.feature.users.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// Which page you're on survives rotation and tab switches; the users themselves come from kmp-query.
class UsersViewModel : ViewModel() {
    var page by mutableIntStateOf(0)
        private set

    fun next() { page++ }
    fun previous() { if (page > 0) page-- }
}
