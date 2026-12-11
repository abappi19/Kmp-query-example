package com.github.abappi19.kmp_query_example.feature.posts.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import com.github.abappi19.kmp_query_example.feature.posts.data.model.PostPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Quote
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

const val POSTS_PER_PAGE = 10

object PostApi {
    suspend fun page(skip: Int): PostPage = httpClient.get("posts") {
        parameter("limit", POSTS_PER_PAGE)
        parameter("skip", skip)
    }.body()

    suspend fun post(id: Int): Post = httpClient.get("posts/$id").body()

    suspend fun comments(postId: Int): CommentPage = httpClient.get("posts/$postId/comments").body()

    suspend fun randomQuote(): Quote = httpClient.get("quotes/random").body()
}
