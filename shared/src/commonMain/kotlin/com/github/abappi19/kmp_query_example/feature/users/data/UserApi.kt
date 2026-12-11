package com.github.abappi19.kmp_query_example.feature.users.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.users.data.model.User
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserPage
import com.github.abappi19.kmp_query_example.feature.users.data.model.UserPosts
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

const val USERS_PER_PAGE = 12

object UserApi {
    // Pages are numbered from 0 here; dummyjson wants skip/limit, so we translate.
    suspend fun page(page: Int): UserPage = httpClient.get("users") {
        parameter("limit", USERS_PER_PAGE)
        parameter("skip", page * USERS_PER_PAGE)
        parameter("select", "firstName,lastName,image,email,company")
    }.body()

    suspend fun user(id: Int): User = httpClient.get("users/$id").body()

    suspend fun posts(id: Int): UserPosts = httpClient.get("users/$id/posts").body()
}
