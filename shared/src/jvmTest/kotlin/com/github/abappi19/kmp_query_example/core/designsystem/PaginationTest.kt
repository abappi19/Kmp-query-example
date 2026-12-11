package com.github.abappi19.kmp_query_example.core.designsystem

import com.github.abappi19.kmp_query_example.core.designsystem.components.pageWindow
import kotlin.test.Test
import kotlin.test.assertEquals

class PaginationTest {
    @Test
    fun windowStaysCentredAndClampedToTheEnds() {
        assertEquals(listOf(0, 1, 2), pageWindow(page = 0, pageCount = 18))
        assertEquals(listOf(4, 5, 6), pageWindow(page = 5, pageCount = 18))
        assertEquals(listOf(15, 16, 17), pageWindow(page = 17, pageCount = 18))
        assertEquals(listOf(0, 1), pageWindow(page = 1, pageCount = 2))
        assertEquals(emptyList(), pageWindow(page = 0, pageCount = 0))
    }
}
