package com.github.abappi19.kmp_query_example.feature.posts.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Comment
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import com.github.abappi19.kmp_query_example.feature.posts.data.model.PostPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Quote
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Reactions
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

const val POSTS_PER_PAGE = 10

object PostApi {
    suspend fun page(skip: Int): PostPage = httpClient.get("posts") {
        parameter("limit", POSTS_PER_PAGE)
        parameter("skip", skip)
    }.body()

    suspend fun post(id: Int): Post = httpClient.get("posts/$id").body()

    suspend fun comments(postId: Int): CommentPage = httpClient.get("posts/$postId/comments").body()

    suspend fun randomQuote(): Quote = httpClient.get("quotes/random").body()

    // Like the other writes, dummyjson only pretends to store these.
    suspend fun react(id: Int, reactions: Reactions): Post = httpClient.put("posts/$id") {
        contentType(ContentType.Application.Json)
        setBody(mapOf("reactions" to reactions))
    }.body()

    suspend fun addComment(postId: Int, body: String, userId: Int): Comment = httpClient.post("comments/add") {
        contentType(ContentType.Application.Json)
        setBody(NewComment(body, postId, userId))
    }.body()
}

@Serializable
private data class NewComment(val body: String, val postId: Int, val userId: Int)
