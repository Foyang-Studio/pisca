package tech.foyang.pisca.app

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import tech.foyang.pisca.core.data.crash.CrashJournal
import tech.foyang.pisca.core.testing.FixedClock
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CrashRecorderTest {
    @Test
    fun `le plantage est écrit avec l'écran ouvert, et un dossier illisible ne lève rien`() {
        val directory = Files.createTempDirectory("crash")
        val clock = FixedClock()
        val recorder = CrashRecorder(directory.toString(), "0.1.0", clock)
        recorder.screen = "Today"
        recorder.record(IllegalStateException("panne"))

        val report = CrashJournal(BundledSQLiteDriver(), directory.resolve("crash.db").toString(), clock).reports().single()
        assertEquals("Today", report.screen)
        assertEquals("0.1.0", report.appVersion)

        CrashRecorder(directory.resolve("absent/sous/dossier").toString(), "0.1.0", clock).record(IllegalStateException())
        directory.toFile().deleteRecursively()
    }

    @Test
    fun `un pilote natif qui ne se charge pas n'empêche ni la construction ni le rapport du plantage`() {
        val recorder = CrashRecorder("absent", "0.1.0", FixedClock(), driver = { throw UnsatisfiedLinkError("sqlite") })
        val crash = IllegalStateException("panne")
        recorder.record(crash)
        assertTrue(crash.suppressed.single() is UnsatisfiedLinkError)
    }
}
