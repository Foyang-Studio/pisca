package tech.foyang.pisca.android

import android.app.Application
import tech.foyang.pisca.app.CrashRecorder
import tech.foyang.pisca.app.crashRecorder

/** Installe le journal de plantage avant tout écran (ENF-4.2) ; le gestionnaire précédent suit. */
class PiscaApplication : Application() {
    lateinit var crashRecorder: CrashRecorder
        private set

    override fun onCreate() {
        super.onCreate()
        val version = packageManager.getPackageInfo(packageName, 0).versionName ?: UNKNOWN_VERSION
        crashRecorder = crashRecorder(filesDir.absolutePath, version)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            crashRecorder.record(error)
            previous?.uncaughtException(thread, error)
        }
    }

    private companion object {
        const val UNKNOWN_VERSION = "inconnue"
    }
}
