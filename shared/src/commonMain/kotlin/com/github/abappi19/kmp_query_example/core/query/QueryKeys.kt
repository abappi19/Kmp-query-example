package com.github.abappi19.kmp_query_example.core.query

import com.github.abappi19.kmp_query_example.feature.posts.data.PostKeys
import com.github.abappi19.kmp_query_example.feature.products.data.ProductKeys
import com.github.abappi19.kmp_query_example.feature.recipes.data.RecipeKeys
import com.github.abappi19.kmp_query_example.feature.users.data.UserKeys
import dev.axonpack.kmpquery.KeyGroup

// Every query key in the app hangs off this object, e.g. QueryKeys.products.detail(3).
// Each feature declares its own group next to its data, and it gets plugged in here.
object QueryKeys : KeyGroup() {
    val products by group(::ProductKeys)
    val users by group(::UserKeys)
    val posts by group(::PostKeys)
    val recipes by group(::RecipeKeys)
}
