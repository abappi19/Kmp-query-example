package com.github.abappi19.kmp_query_example.feature.users.data

import dev.axonpack.kmpquery.KeyGroup
import dev.axonpack.kmpquery.QueryKey

class UserKeys(prefix: QueryKey) : KeyGroup(prefix) {
    val page by keyWith<Int>()      // ["users", "page", 0]
    val feed by key()               // ["users", "feed"], the endless list on phones
    val detail by keyWith<Int>()    // ["users", "detail", id]
    val posts by keyWith<Int>()     // ["users", "posts", id]
}
