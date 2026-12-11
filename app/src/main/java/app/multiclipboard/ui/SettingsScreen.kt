package app.multiclipboard.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.multiclipboard.BuildConfig
import app.multiclipboard.MainViewModel
import app.multiclipboard.R
import app.multiclipboard.Screen
import app.multiclipboard.core.DebugLog
import app.multiclipboard.core.Languages
import app.multiclipboard.core.LogPolicy
import app.multiclipboard.data.Prefs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel, language: String, onLanguageSelected: (String) -> Unit) {
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = { BackButton { viewModel.back() } },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LanguageSection(language, onLanguageSelected)
            CopySection(viewModel)
            LogSection(viewModel)
            AboutSection()
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The language list stays folded until the row is tapped. */
@Composable
private fun LanguageSection(current: String, onSelect: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    SectionCard {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button) { expanded = !expanded }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                SectionTitle(stringResource(R.string.language))
                Text(
                    Languages.byCode(current).nativeName,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(bottom = 8.dp)) {
                Languages.all.forEach { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = item.code == current,
                                role = Role.RadioButton,
                                onClick = { onSelect(item.code) },
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = item.code == current, onClick = null)
                        Spacer(Modifier.width(16.dp))
                        Text(item.nativeName, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CopySection(viewModel: MainViewModel) {
    val steps = Prefs.INTERVAL_STEPS
    val locale = appLocale()
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(R.string.copying_section))
            Text(
                stringResource(R.string.interval_label, formatSeconds(viewModel.intervalMs, locale)),
                style = MaterialTheme.typography.bodyLarge,
            )
            Slider(
                value = steps.indexOf(viewModel.intervalMs).coerceAtLeast(0).toFloat(),
                onValueChange = { position ->
                    viewModel.changeInterval(steps[position.roundToInt().coerceIn(0, steps.lastIndex)])
                },
                valueRange = 0f..steps.lastIndex.toFloat(),
                steps = steps.size - 2,
            )
            Hint(stringResource(R.string.interval_hint))

            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = viewModel.reverseOrder,
                        role = Role.Switch,
                        onValueChange = viewModel::changeReverseOrder,
                    )
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.reverse_order), style = MaterialTheme.typography.bodyLarge)
                    Hint(stringResource(R.string.reverse_order_hint))
                }
                Spacer(Modifier.width(12.dp))
                Switch(checked = viewModel.reverseOrder, onCheckedChange = null)
            }
            Hint(stringResource(R.string.background_note))
        }
    }
}

@Composable
private fun LogSection(viewModel: MainViewModel) {
    // The state changes by itself when a time window ends, so it is checked once per second.
    val active by produceState(
        initialValue = DebugLog.isActive(),
        viewModel.logMinutes, viewModel.logPermanent, viewModel.logManual,
    ) {
        while (true) {
            value = DebugLog.isActive()
            delay(1000)
        }
    }
    var minutesText by remember { mutableStateOf(viewModel.logMinutes.toString()) }

    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionTitle(stringResource(R.string.debug_log))
            Text(
                stringResource(if (active) R.string.log_active else R.string.log_inactive),
                style = MaterialTheme.typography.bodyLarge,
                color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
            )
            Hint(stringResource(R.string.log_explain))

            OutlinedTextField(
                value = minutesText,
                onValueChange = { input ->
                    val digits = input.filter { it in '0'..'9' }.take(6)
                    minutesText = digits
                    val minutes = digits.toIntOrNull()
                    if (minutes != null && minutes in LogPolicy.MIN_MINUTES..LogPolicy.MAX_MINUTES) {
                        viewModel.changeLogMinutes(minutes)
                    }
                },
                label = { Text(stringResource(R.string.log_minutes)) },
                singleLine = true,
                enabled = !viewModel.logPermanent,
                isError = (minutesText.toIntOrNull() ?: 0) !in LogPolicy.MIN_MINUTES..LogPolicy.MAX_MINUTES,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = viewModel.logPermanent,
                        role = Role.Switch,
                        onValueChange = viewModel::changeLogPermanent,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.log_permanent),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Switch(checked = viewModel.logPermanent, onCheckedChange = null)
            }

            if (viewModel.logManual) {
                Hint(stringResource(R.string.log_manual_note))
                OutlinedButton(
                    onClick = { viewModel.changeLogManual(false) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.log_deactivate_now)) }
            } else {
                FilledTonalButton(
                    onClick = { viewModel.changeLogManual(true) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(stringResource(R.string.log_activate_now)) }
            }

            OutlinedButton(
                onClick = { viewModel.open(Screen.DEBUG_LOG) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.open_log)) }
        }
    }
}

@Composable
private fun AboutSection() {
    SectionCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionTitle(stringResource(R.string.about))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodyMedium,
            )
            Hint(stringResource(R.string.offline_note))
        }
    }
}
