package com.github.abappi19.kmp_query_example.feature.posts.data

import dev.axonpack.kmpquery.KeyGroup
import dev.axonpack.kmpquery.QueryKey

class PostKeys(prefix: QueryKey) : KeyGroup(prefix) {
    val feed by key()                   // ["posts", "feed"]
    val detail by keyWith<Int>()        // ["posts", "detail", id]
    val comments by keyWith<Int>()      // ["posts", "comments", id]
    val quote by key()                  // ["posts", "quote"]
    val local by key()                  // ["posts", "local"], your likes and comments, kept on this device
}
