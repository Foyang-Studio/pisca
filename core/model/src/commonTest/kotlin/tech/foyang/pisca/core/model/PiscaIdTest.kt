package tech.foyang.pisca.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PiscaIdTest {
    @Test
    fun `deux identifiants successifs sont en version 7, d'horodatage croissant`() {
        val a = PiscaId.new()
        val b = PiscaId.new()
        // On ne compare que l'horodatage (48 premiers bits) : la monotonie dans la même
        // milliseconde n'est pas garantie, et l'ordre de l'historique ne repose pas sur l'id.
        val timestamp = { id: PiscaId -> id.value.replace("-", "").take(12) }
        assertTrue(timestamp(a) <= timestamp(b), "Horodatages UUIDv7 : ${a.value} puis ${b.value}")
        assertEquals('7', a.value[14])
        assertEquals('7', b.value[14])
    }
}
