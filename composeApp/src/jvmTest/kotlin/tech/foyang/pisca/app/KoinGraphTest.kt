package tech.foyang.pisca.app

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import kotlin.test.Test

class KoinGraphTest {
    /** Compense l'absence de contrôle du graphe à la compilation (ADR-001 §3.2). */
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `le graphe se résout`() {
        appModule().verify()
    }
}
