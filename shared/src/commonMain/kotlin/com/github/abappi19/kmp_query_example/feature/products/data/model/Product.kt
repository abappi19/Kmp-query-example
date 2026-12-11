package com.github.abappi19.kmp_query_example.feature.products.data.model

import kotlinx.serialization.Serializable

// One page from /products. We ask for only a handful of fields so the list stays light.
@Serializable
data class ProductPage(
    val products: List<ProductSummary>,
    val total: Int,
    val skip: Int,
    val limit: Int,
)

@Serializable
data class ProductSummary(
    val id: Int,
    val title: String,
    val price: Double,
    val thumbnail: String,
    val rating: Double = 0.0,
    val category: String = "",
    val brand: String? = null,
    val discountPercentage: Double = 0.0,
)

@Serializable
data class Product(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val brand: String? = null,
    val tags: List<String> = emptyList(),
    val images: List<String> = emptyList(),
    val thumbnail: String = "",
    val availabilityStatus: String? = null,
    val shippingInformation: String? = null,
    val warrantyInformation: String? = null,
    val returnPolicy: String? = null,
    val reviews: List<Review> = emptyList(),
)

@Serializable
data class Review(
    val rating: Int,
    val comment: String,
    val reviewerName: String,
    val date: String,
)

@Serializable
data class Category(val slug: String, val name: String)

// What the grid is showing. It's part of the query key, so every filter gets its own cache entry
// and switching back to one you've already seen is instant.
data class ProductFilter(val query: String = "", val category: String? = null)

// What the editor sends to dummyjson for an add or an update.
@Serializable
data class ProductDraft(
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
)
