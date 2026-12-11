package com.github.abappi19.kmp_query_example.feature.products.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.products.data.model.Category
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductDraft
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductFilter
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

const val PAGE_SIZE = 20

// Plain network calls. Caching, retries and deduping are kmp-query's job, not this file's.
object ProductApi {
    private const val SUMMARY_FIELDS = "title,price,thumbnail,rating,category,brand,discountPercentage"

    // dummyjson can search or filter by category, but not both at once, so a search wins.
    suspend fun page(filter: ProductFilter, skip: Int): ProductPage {
        val path = when {
            filter.query.isNotEmpty() -> "products/search"
            filter.category != null -> "products/category/${filter.category}"
            else -> "products"
        }
        return httpClient.get(path) {
            if (filter.query.isNotEmpty()) parameter("q", filter.query)
            parameter("limit", PAGE_SIZE)
            parameter("skip", skip)
            parameter("select", SUMMARY_FIELDS)
        }.body()
    }

    suspend fun categories(): List<Category> = httpClient.get("products/categories").body()

    suspend fun product(id: Int): Product = httpClient.get("products/$id").body()

    // dummyjson fakes writes: it answers as if it saved them but nothing actually changes on the
    // server. Adds always come back as id 195, and editing or deleting that id returns a 404.
    suspend fun add(draft: ProductDraft): Product = httpClient.post("products/add") {
        contentType(ContentType.Application.Json)
        setBody(draft)
    }.body()

    suspend fun update(id: Int, draft: ProductDraft): Product = httpClient.put("products/$id") {
        contentType(ContentType.Application.Json)
        setBody(draft)
    }.body()

    suspend fun delete(id: Int): Product = httpClient.delete("products/$id").body()
}
