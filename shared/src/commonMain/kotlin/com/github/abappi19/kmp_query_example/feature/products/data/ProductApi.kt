package com.github.abappi19.kmp_query_example.feature.products.data

import com.github.abappi19.kmp_query_example.core.network.httpClient
import com.github.abappi19.kmp_query_example.feature.products.data.model.Product
import com.github.abappi19.kmp_query_example.feature.products.data.model.ProductPage
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

const val PAGE_SIZE = 20

// Plain network calls. Caching, retries and deduping are kmp-query's job, not this file's.
object ProductApi {
    private const val SUMMARY_FIELDS = "title,price,thumbnail,rating,category,brand,discountPercentage"

    suspend fun page(skip: Int): ProductPage = httpClient.get("products") {
        parameter("limit", PAGE_SIZE)
        parameter("skip", skip)
        parameter("select", SUMMARY_FIELDS)
    }.body()

    suspend fun product(id: Int): Product = httpClient.get("products/$id").body()
}
