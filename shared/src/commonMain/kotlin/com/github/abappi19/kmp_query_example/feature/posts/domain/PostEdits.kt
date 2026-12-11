package com.github.abappi19.kmp_query_example.feature.posts.domain

import com.github.abappi19.kmp_query_example.core.query.QueryKeys
import com.github.abappi19.kmp_query_example.core.query.localStore
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Comment
import com.github.abappi19.kmp_query_example.feature.posts.data.model.CommentPage
import com.github.abappi19.kmp_query_example.feature.posts.data.model.Post
import kotlinx.serialization.Serializable

/** What you did to posts that dummyjson won't remember: extra likes per post and your comments. */
@Serializable
data class PostEdits(val likes: Map<Int, Int> = emptyMap(), val comments: Map<Int, List<Comment>> = emptyMap()) {
    fun applyTo(post: Post): Post =
        likes[post.id]?.let { extra -> post.copy(reactions = post.reactions.copy(likes = post.reactions.likes + extra)) } ?: post

    fun applyTo(postId: Int, page: CommentPage): CommentPage {
        val mine = comments[postId].orEmpty()
        return if (mine.isEmpty()) page else page.copy(comments = page.comments + mine, total = page.total + mine.size)
    }
}

internal val postEdits = localStore(QueryKeys.posts.local, PostEdits())
