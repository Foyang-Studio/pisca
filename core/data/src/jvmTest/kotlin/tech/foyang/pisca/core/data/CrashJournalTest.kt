package tech.foyang.pisca.core.data

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import tech.foyang.pisca.core.data.crash.CrashJournal
import tech.foyang.pisca.core.testing.FixedClock
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class CrashJournalTest {
    private val directory = Files.createTempDirectory("crash")
    private val file = directory.resolve("crash.db").toString()
    private val clock = FixedClock()

    private fun journal() = CrashJournal(BundledSQLiteDriver(), file, clock)

    @AfterTest
    fun clean() {
        directory.toFile().deleteRecursively()
    }

    @Test
    fun `un plantage s'écrit et se relit après réouverture, avec sa pile, sa version et son écran`() {
        journal().record("1.0.0", "Today", IllegalStateException("bac introuvable"))

        val report = journal().reports().single()
        assertEquals("1.0.0", report.appVersion)
        assertEquals("Today", report.screen)
        assertEquals(clock.now().toEpochMilliseconds(), report.occurredAt)
        assertTrue(report.stack.startsWith("java.lang.IllegalStateException: bac introuvable"))
        assertTrue("CrashJournalTest" in report.stack)
    }

    @Test
    fun `l'écran peut être inconnu, au démarrage`() {
        journal().record("1.0.0", null, IllegalStateException())
        assertEquals(null, journal().reports().single().screen)
    }

    @Test
    fun `le journal garde les cinquante plantages les plus récents, du plus récent au plus ancien`() {
        val journal = journal()
        repeat(55) {
            clock.advance(1.seconds)
            journal.record("1.0.$it", null, IllegalStateException("n$it"))
        }
        val reports = journal.reports()
        assertEquals(50, reports.size)
        assertEquals("1.0.54", reports.first().appVersion)
        assertEquals("1.0.5", reports.last().appVersion)
    }
}
