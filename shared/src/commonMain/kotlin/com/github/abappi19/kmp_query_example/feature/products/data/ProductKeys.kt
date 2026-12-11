package com.github.abappi19.kmp_query_example.feature.products.data

import dev.axonpack.kmpquery.KeyGroup
import dev.axonpack.kmpquery.QueryKey

class ProductKeys(prefix: QueryKey) : KeyGroup(prefix) {
    val list by key()               // ["products", "list"]
    val detail by keyWith<Int>()    // ["products", "detail", id]
}
