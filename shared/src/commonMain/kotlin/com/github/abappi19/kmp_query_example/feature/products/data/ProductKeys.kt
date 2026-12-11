package com.github.abappi19.kmp_query_example.feature.products.data

import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import dev.axonpack.kmpquery.KeyGroup
import dev.axonpack.kmpquery.QueryKey

class ProductKeys(prefix: QueryKey) : KeyGroup(prefix) {
    val feed by keyWith<ProductFilter>()    // ["products", "feed", ProductFilter(...)]
    val allFeeds = keyOf("feed")            // ["products", "feed"], every filter at once
    val categories by key()                 // ["products", "categories"]
    val detail by keyWith<Int>()            // ["products", "detail", id]
    val local by key()                      // ["products", "local"], your adds, edits and deletes, kept on this device
}
