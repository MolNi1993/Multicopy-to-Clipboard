package app.multiclipboard.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import app.multiclipboard.R
import java.util.Locale

/** Locale of the language chosen inside the app. */
@Composable
fun appLocale(): Locale = LocalConfiguration.current.locales[0]

/** Whole number written with the digits of the app language. */
@Composable
fun localizedNumber(value: Int): String = String.format(appLocale(), "%d", value)

/** Milliseconds as seconds without needless decimals: 500 -> 0.5, 750 -> 0.75, 2000 -> 2. */
fun formatSeconds(milliseconds: Int, locale: Locale): String = when {
    milliseconds % 1000 == 0 -> String.format(locale, "%d", milliseconds / 1000)
    milliseconds % 100 == 0 -> String.format(locale, "%.1f", milliseconds / 1000.0)
    else -> String.format(locale, "%.2f", milliseconds / 1000.0)
}

@Composable
fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
    }
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(content = content)
    }
}
