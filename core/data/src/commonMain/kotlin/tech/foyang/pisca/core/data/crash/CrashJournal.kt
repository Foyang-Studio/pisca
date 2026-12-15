package tech.foyang.pisca.core.data.crash

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.execSQL
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.PiscaId

/**
 * Journal de plantage local (ENF-4.2, ADR-007 §1) : rien n'est envoyé automatiquement.
 *
 * Il vit dans son propre fichier, hors de Room, pour deux raisons :
 * - il s'écrit de façon synchrone, depuis le gestionnaire d'exceptions d'un processus qui meurt,
 *   sans coroutine (R6) ;
 * - il survit à une base principale illisible, par exemple après une migration ratée.
 *
 * Il garde les [LIMIT] plantages les plus récents.
 */
public class CrashJournal(
    private val driver: SQLiteDriver,
    private val fileName: String,
    private val clock: FarmClock,
) {
    public fun record(
        appVersion: String,
        screen: String?,
        error: Throwable,
    ) {
        use { connection ->
            connection.prepare(INSERT).use {
                it.bindText(1, PiscaId.new().value)
                it.bindLong(2, clock.now().toEpochMilliseconds())
                it.bindText(3, appVersion)
                if (screen == null) it.bindNull(4) else it.bindText(4, screen)
                it.bindText(5, error.stackTraceToString())
                it.step()
            }
            connection.prepare(TRIM).use {
                it.bindLong(1, LIMIT)
                it.step()
            }
        }
    }

    /** Du plus récent au plus ancien. */
    public fun reports(): List<CrashReport> =
        use { connection ->
            connection.prepare(SELECT).use {
                buildList {
                    while (it.step()) {
                        add(
                            CrashReport(
                                id = it.getText(0),
                                occurredAt = it.getLong(1),
                                appVersion = it.getText(2),
                                screen = if (it.isNull(3)) null else it.getText(3),
                                stack = it.getText(4),
                            ),
                        )
                    }
                }
            }
        }

    private fun <T> use(block: (SQLiteConnection) -> T): T {
        val connection = driver.open(fileName)
        try {
            connection.execSQL(CREATE)
            return block(connection)
        } finally {
            connection.close()
        }
    }

    private companion object {
        const val LIMIT = 50L
        const val CREATE =
            "CREATE TABLE IF NOT EXISTS crash_report (id TEXT PRIMARY KEY NOT NULL, occurredAt INTEGER NOT NULL, " +
                "appVersion TEXT NOT NULL, screen TEXT, stack TEXT NOT NULL)"
        const val INSERT = "INSERT INTO crash_report (id, occurredAt, appVersion, screen, stack) VALUES (?, ?, ?, ?, ?)"
        const val TRIM =
            "DELETE FROM crash_report WHERE id NOT IN (SELECT id FROM crash_report ORDER BY occurredAt DESC, id DESC LIMIT ?)"
        const val SELECT = "SELECT id, occurredAt, appVersion, screen, stack FROM crash_report ORDER BY occurredAt DESC, id DESC"
    }
}
