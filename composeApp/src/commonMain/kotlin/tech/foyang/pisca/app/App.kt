package tech.foyang.pisca.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import tech.foyang.pisca.core.designsystem.PiscaTheme
import tech.foyang.pisca.core.domain.FarmClock
import tech.foyang.pisca.core.model.Route
import tech.foyang.pisca.feature.today.TodayScreen
import kotlin.time.Clock

/** Graphe Koin du spike : une seule liaison, l'horloge (R7). */
public fun appModule(): Module =
    module {
        single<FarmClock> { FarmClock { Clock.System.now() } }
    }

/** Assemblage : thème, injection, navigation typée (Navigation 3). */
@Composable
public fun App(platform: String) {
    KoinApplication(koinConfiguration { modules(appModule()) }) {
        PiscaTheme {
            val clock = koinInject<FarmClock>()
            val backStack = remember { mutableStateListOf<Route>(Route.Today) }
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryProvider = { route ->
                    when (route) {
                        Route.Today -> NavEntry(route) { TodayScreen("$platform · ${clock.now()}") }
                    }
                },
            )
        }
    }
}
