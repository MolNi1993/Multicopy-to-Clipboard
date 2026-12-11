package app.multiclipboard.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.multiclipboard.FieldEntry
import app.multiclipboard.MainViewModel
import app.multiclipboard.R
import app.multiclipboard.Screen
import app.multiclipboard.copy.CopyController
import app.multiclipboard.copy.CopyState
import app.multiclipboard.core.Splitter
import app.multiclipboard.data.InputMode
import app.multiclipboard.data.Template

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel, onCopy: () -> Unit, onQuit: () -> Unit) {
    val copyState by CopyController.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    var menuOpen by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    var showSaveTemplate by remember { mutableStateOf(false) }
    var templateToApply by remember { mutableStateOf<Template?>(null) }

    val entries = viewModel.currentEntries()
    val copyCount = minOf(entries.size, Splitter.MAX_ENTRIES)

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.open(Screen.TEMPLATES) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = stringResource(R.string.templates),
                        )
                    }
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.menu))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.templates)) },
                            onClick = { menuOpen = false; viewModel.open(Screen.TEMPLATES) },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.settings)) },
                            onClick = { menuOpen = false; viewModel.open(Screen.SETTINGS) },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.debug_log)) },
                            onClick = { menuOpen = false; viewModel.open(Screen.DEBUG_LOG) },
                        )
                    }
                },
            )
        },
        bottomBar = {
            BottomActions(
                state = copyState,
                copyCount = copyCount,
                onCopy = {
                    focusManager.clearFocus()
                    onCopy()
                },
                onCancel = viewModel::cancelCopy,
                onReset = { showReset = true },
                onQuit = onQuit,
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            ModeTabs(viewModel.mode, viewModel::selectMode)
            Box(Modifier.weight(1f)) {
                when (viewModel.mode) {
                    InputMode.FIELDS -> FieldsPane(
                        viewModel = viewModel,
                        onSaveTemplate = { showSaveTemplate = true },
                        onPickTemplate = { template ->
                            if (viewModel.hasFieldInput()) templateToApply = template
                            else viewModel.applyTemplate(template)
                        },
                    )

                    InputMode.SPACE -> SplitPane(
                        text = viewModel.spaceText,
                        onChange = viewModel::updateSpaceText,
                        hint = stringResource(R.string.space_hint),
                        entries = entries,
                    )

                    InputMode.SEMICOLON -> SplitPane(
                        text = viewModel.semicolonText,
                        onChange = viewModel::updateSemicolonText,
                        hint = stringResource(R.string.semicolon_hint),
                        entries = entries,
                    )
                }
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.reset_title)) },
            text = { Text(stringResource(R.string.reset_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showReset = false
                    focusManager.clearFocus()
                    viewModel.resetInputs()
                }) { Text(stringResource(R.string.reset)) }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    templateToApply?.let { template ->
        AlertDialog(
            onDismissRequest = { templateToApply = null },
            title = { Text(stringResource(R.string.replace_title)) },
            text = { Text(stringResource(R.string.replace_message)) },
            confirmButton = {
                TextButton(onClick = {
                    templateToApply = null
                    viewModel.applyTemplate(template)
                }) { Text(stringResource(R.string.replace)) }
            },
            dismissButton = {
                TextButton(onClick = { templateToApply = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    if (showSaveTemplate) {
        SaveTemplateDialog(
            initialName = viewModel.templates.firstOrNull { it.id == viewModel.activeTemplateId }?.name.orEmpty(),
            nameExists = viewModel::templateNameExists,
            onDismiss = { showSaveTemplate = false },
            onSave = { name, includeTexts ->
                showSaveTemplate = false
                viewModel.saveFieldsAsTemplate(name, includeTexts)
            },
        )
    }
}

@Composable
private fun ModeTabs(mode: InputMode, onSelect: (InputMode) -> Unit) {
    val labels = listOf(
        InputMode.FIELDS to stringResource(R.string.mode_fields),
        InputMode.SPACE to stringResource(R.string.mode_space),
        InputMode.SEMICOLON to stringResource(R.string.mode_semicolon),
    )
    PrimaryTabRow(selectedTabIndex = mode.ordinal) {
        labels.forEach { (value, label) ->
            Tab(
                selected = mode == value,
                onClick = { onSelect(value) },
                text = {
                    Text(
                        label,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                },
            )
        }
    }
}

@Composable
private fun FieldsPane(
    viewModel: MainViewModel,
    onSaveTemplate: () -> Unit,
    onPickTemplate: (Template) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TemplateStrip(
            templates = viewModel.templates,
            activeId = viewModel.activeTemplateId,
            onPick = onPickTemplate,
            onManage = { viewModel.open(Screen.TEMPLATES) },
        )

        val lastIndex = viewModel.fields.lastIndex
        viewModel.fields.forEachIndexed { index, entry ->
            key(entry.id) {
                FieldRow(
                    index = index,
                    entry = entry,
                    isLast = index == lastIndex,
                    canRemove = viewModel.fields.size > 1,
                    requestFocus = viewModel.focusFieldId == entry.id,
                    onFocusHandled = { viewModel.focusFieldId = null },
                    onChange = { viewModel.updateField(entry.id, it) },
                    onRemove = { viewModel.removeField(entry.id) },
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = viewModel::addField,
                enabled = viewModel.fields.size < Splitter.MAX_ENTRIES,
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.add_field))
            }
            Spacer(Modifier.weight(1f))
            Text(
                localizedNumber(viewModel.fields.size) + " / " + localizedNumber(Splitter.MAX_ENTRIES),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TextButton(onClick = onSaveTemplate) {
            Icon(
                painterResource(R.drawable.ic_save),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.save_as_template))
        }
    }
}

@Composable
private fun TemplateStrip(
    templates: List<Template>,
    activeId: String?,
    onPick: (Template) -> Unit,
    onManage: () -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.templates),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onManage) { Text(stringResource(R.string.manage)) }
        }
        if (templates.isEmpty()) {
            Text(
                stringResource(R.string.no_templates),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                templates.forEach { template ->
                    FilterChip(
                        selected = template.id == activeId,
                        onClick = { onPick(template) },
                        label = {
                            Text(
                                template.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 180.dp),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FieldRow(
    index: Int,
    entry: FieldEntry,
    isLast: Boolean,
    canRemove: Boolean,
    requestFocus: Boolean,
    onFocusHandled: () -> Unit,
    onChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val requester = remember { FocusRequester() }
    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            runCatching { requester.requestFocus() }
            onFocusHandled()
        }
    }
    val number = localizedNumber(index + 1)
    OutlinedTextField(
        value = entry.text,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(requester),
        label = {
            Text(
                entry.label.ifBlank { stringResource(R.string.field_n, index + 1) },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = {
            Text(
                number,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        trailingIcon = if (canRemove) {
            {
                // A bin, not a cross: the cross is used for "clear text" in the other two modes.
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.remove_field),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = if (isLast) ImeAction.Done else ImeAction.Next),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SplitPane(
    text: String,
    onChange: (String) -> Unit,
    hint: String,
    entries: List<String>,
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = text,
            onValueChange = onChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 132.dp),
            label = { Text(stringResource(R.string.input_label)) },
            trailingIcon = if (text.isNotEmpty()) {
                {
                    IconButton(onClick = { onChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_input))
                    }
                }
            } else null,
            minLines = 4,
            maxLines = 10,
        )
        Text(
            stringResource(R.string.entries_detected, entries.size),
            style = MaterialTheme.typography.titleSmall,
        )
        if (entries.size > Splitter.MAX_ENTRIES) {
            Text(
                stringResource(R.string.entries_limit, Splitter.MAX_ENTRIES),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            entries.take(Splitter.MAX_ENTRIES).forEachIndexed { index, entry ->
                EntryChip(index + 1, entry)
            }
        }
    }
}

@Composable
private fun EntryChip(number: Int, text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                localizedNumber(number),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text.replace('\n', ' '),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 240.dp),
            )
        }
    }
}

@Composable
private fun BottomActions(
    state: CopyState,
    copyCount: Int,
    onCopy: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit,
    onQuit: () -> Unit,
) {
    Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusLine(state)
            if (state is CopyState.Running) {
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.cancel), style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Button(
                    onClick = onCopy,
                    enabled = copyCount > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Icon(
                        painterResource(R.drawable.ic_copy),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.copy) + " (" + localizedNumber(copyCount) + ")",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                    Icon(
                        painterResource(R.drawable.ic_reset),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.reset), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(onClick = onQuit, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.quit), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StatusLine(state: CopyState) {
    when (state) {
        CopyState.Idle -> Unit

        is CopyState.Running -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val shown = state.done.coerceIn(1, state.total.coerceAtLeast(1))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.status_copying, shown, state.total),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                val percent = if (state.total > 0) state.done * 100 / state.total else 0
                Text(
                    localizedNumber(percent) + " %",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { if (state.total > 0) state.done.toFloat() / state.total else 0f },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is CopyState.Finished -> {
            if (state.copied > 0) {
                Text(
                    stringResource(R.string.status_done, state.copied),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                )
            }
            if (state.failed > 0) {
                Text(
                    stringResource(R.string.status_error),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }

        is CopyState.Cancelled -> Text(
            stringResource(R.string.status_cancelled, state.copied, state.total),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SaveTemplateDialog(
    initialName: String,
    nameExists: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var includeTexts by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.save_as_template)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.template_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                )
                if (name.isNotBlank() && nameExists(name)) {
                    Text(
                        stringResource(R.string.overwrite_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = includeTexts, onCheckedChange = { includeTexts = it })
                    Text(
                        stringResource(R.string.include_texts),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, includeTexts) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}
