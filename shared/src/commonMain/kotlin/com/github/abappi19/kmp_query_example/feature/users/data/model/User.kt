package com.github.abappi19.kmp_query_example.feature.users.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserPage(val users: List<UserSummary>, val total: Int, val skip: Int, val limit: Int)

@Serializable
data class UserSummary(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val image: String,
    val email: String,
    val company: Company? = null,
) {
    val name get() = "$firstName $lastName"
}

@Serializable
data class User(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val username: String = "",
    val age: Int = 0,
    val email: String = "",
    val phone: String = "",
    val birthDate: String = "",
    val image: String = "",
    val university: String? = null,
    val company: Company? = null,
    val address: Address? = null,
) {
    val name get() = "$firstName $lastName"
}

@Serializable
data class Company(val name: String, val title: String = "", val department: String = "")

@Serializable
data class Address(val address: String = "", val city: String = "", val state: String = "", val country: String = "")

@Serializable
data class UserPosts(val posts: List<UserPost>, val total: Int)

@Serializable
data class UserPost(val id: Int, val title: String, val body: String, val views: Int = 0)
