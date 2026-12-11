package com.github.abappi19.kmp_query_example

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
