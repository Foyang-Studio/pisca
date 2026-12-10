package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PiscaIdTest {
    @Test
    fun `deux identifiants successifs sont croissants et en version 7`() {
        val a = PiscaId.new()
        val b = PiscaId.new()
        assertTrue(a.value < b.value, "UUIDv7 ordonnés : ${a.value} puis ${b.value}")
        assertEquals('7', a.value[14])
    }
}
