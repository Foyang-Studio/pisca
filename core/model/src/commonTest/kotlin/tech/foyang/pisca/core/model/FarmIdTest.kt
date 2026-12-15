package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class FarmIdTest {
    @Test
    fun `une ferme relue garde son identifiant`() {
        val id = FarmId.new()
        assertEquals(id, FarmId.of(id.value))
    }

    @Test
    fun `deux fermes ont deux identifiants`() {
        assertNotEquals(FarmId.new(), FarmId.new())
    }

    @Test
    fun `un identifiant mal formé est refusé`() {
        assertFailsWith<IllegalArgumentException> { FarmId.of("ferme-a") }
    }

    @Test
    fun `chaque source se relit depuis son code`() {
        RecordSource.entries.forEach { assertEquals(it, RecordSource.of(it.code)) }
    }
}
