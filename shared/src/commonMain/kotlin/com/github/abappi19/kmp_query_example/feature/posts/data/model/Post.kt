package com.github.abappi19.kmp_query_example.feature.posts.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PostPage(val posts: List<Post>, val total: Int, val skip: Int, val limit: Int)

@Serializable
data class Post(
    val id: Int,
    val title: String,
    val body: String,
    val userId: Int,
    val tags: List<String> = emptyList(),
    val reactions: Reactions = Reactions(),
    val views: Int = 0,
)

@Serializable
data class Reactions(val likes: Int = 0, val dislikes: Int = 0)

@Serializable
data class CommentPage(val comments: List<Comment>, val total: Int)

@Serializable
data class Comment(val id: Int, val body: String, val postId: Int, val likes: Int = 0, val user: CommentUser)

@Serializable
data class CommentUser(val id: Int, val username: String, val fullName: String)

@Serializable
data class Quote(val id: Int, val quote: String, val author: String)
