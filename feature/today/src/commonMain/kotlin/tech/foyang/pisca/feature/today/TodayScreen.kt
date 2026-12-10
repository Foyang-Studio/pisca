package tech.foyang.pisca.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import tech.foyang.pisca.core.designsystem.resources.Res
import tech.foyang.pisca.core.designsystem.resources.bonjour
import tech.foyang.pisca.core.designsystem.resources.poissons

/** Écran « bonjour » du spike (spike-m1.md, S2) : aucun code métier. */
@Composable
public fun TodayScreen(
    platform: String,
    modifier: Modifier = Modifier,
) {
    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(Res.string.bonjour), style = MaterialTheme.typography.headlineMedium)
            Text(pluralStringResource(Res.plurals.poissons, SPIKE_FISH, SPIKE_FISH), style = MaterialTheme.typography.bodyLarge)
            Text(platform, style = MaterialTheme.typography.labelMedium)
        }
    }
}

private const val SPIKE_FISH = 238
