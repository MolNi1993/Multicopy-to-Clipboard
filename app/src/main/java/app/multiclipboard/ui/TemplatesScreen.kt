package app.multiclipboard.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.multiclipboard.EditorField
import app.multiclipboard.MainViewModel
import app.multiclipboard.R
import app.multiclipboard.Screen
import app.multiclipboard.core.Splitter
import app.multiclipboard.data.Template

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(viewModel: MainViewModel) {
    var toDelete by remember { mutableStateOf<Template?>(null) }
    var toApply by remember { mutableStateOf<Template?>(null) }

    fun use(template: Template) {
        viewModel.applyTemplate(template)
        // Return to the form, wherever this screen was opened from.
        while (viewModel.screen != Screen.MAIN) {
            if (!viewModel.back()) break
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.templates)) },
                navigationIcon = { BackButton { viewModel.back() } },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::newTemplate,
                // The extended button hides its text from screen readers, so the icon carries the name.
                icon = { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.new_template)) },
                text = { Text(stringResource(R.string.new_template)) },
            )
        },
    ) { inner ->
        if (viewModel.templates.isEmpty()) {
            Box(
                Modifier
                    .padding(inner)
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.no_templates),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                Modifier
                    .padding(inner)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(viewModel.templates, key = { it.id }) { template ->
                    TemplateCard(
                        template = template,
                        onUse = {
                            if (viewModel.hasFieldInput()) toApply = template else use(template)
                        },
                        onEdit = { viewModel.editTemplate(template) },
                        onDelete = { toDelete = template },
                    )
                }
            }
        }
    }

    toDelete?.let { template ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.delete_template_title)) },
            text = { Text(stringResource(R.string.delete_template_message, template.name)) },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    viewModel.deleteTemplate(template.id)
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    toApply?.let { template ->
        AlertDialog(
            onDismissRequest = { toApply = null },
            title = { Text(stringResource(R.string.replace_title)) },
            text = { Text(stringResource(R.string.replace_message)) },
            confirmButton = {
                TextButton(onClick = {
                    toApply = null
                    use(template)
                }) { Text(stringResource(R.string.replace)) }
            },
            dismissButton = {
                TextButton(onClick = { toApply = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun TemplateCard(
    template: Template,
    onUse: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    SectionCard {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 8.dp)) {
            Text(
                template.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.fields_count, template.fields.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(onClick = onUse) { Text(stringResource(R.string.use)) }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.edit))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.delete),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditorScreen(viewModel: MainViewModel) {
    val state = viewModel.editor ?: return
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var showDiscard by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var nameMissing by remember { mutableStateOf(false) }

    fun leave() {
        if (state.isDirty) showDiscard = true else viewModel.back()
    }

    fun save() {
        focusManager.clearFocus()
        if (viewModel.editorSave()) {
            Toast.makeText(context, R.string.template_saved, Toast.LENGTH_SHORT).show()
        } else {
            nameMissing = true
        }
    }

    BackHandler { leave() }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.templateId == null) R.string.new_template else R.string.edit_template
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = { BackButton { leave() } },
                actions = {
                    TextButton(onClick = { save() }) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.save))
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = {
                    state.name = it
                    nameMissing = false
                },
                label = { Text(stringResource(R.string.template_name)) },
                singleLine = true,
                isError = nameMissing,
                supportingText = if (nameMissing) {
                    { Text(stringResource(R.string.name_required)) }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            val lastIndex = state.fields.lastIndex
            state.fields.forEachIndexed { index, field ->
                key(field.id) {
                    EditorFieldCard(
                        index = index,
                        field = field,
                        canMoveUp = index > 0,
                        canMoveDown = index < lastIndex,
                        canRemove = state.fields.size > 1,
                        onLabel = { viewModel.editorUpdateField(field.id, label = it) },
                        onDefault = { viewModel.editorUpdateField(field.id, defaultText = it) },
                        onMoveUp = { viewModel.editorMoveField(field.id, -1) },
                        onMoveDown = { viewModel.editorMoveField(field.id, 1) },
                        onRemove = { viewModel.editorRemoveField(field.id) },
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = viewModel::editorAddField,
                    enabled = state.fields.size < Splitter.MAX_ENTRIES,
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_field))
                }
                Spacer(Modifier.weight(1f))
                Text(
                    localizedNumber(state.fields.size) + " / " + localizedNumber(Splitter.MAX_ENTRIES),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (state.templateId != null) {
                TextButton(onClick = { showDelete = true }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text(stringResource(R.string.discard_title)) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscard = false
                    viewModel.back()
                }) { Text(stringResource(R.string.discard)) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscard = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(stringResource(R.string.delete_template_title)) },
            text = { Text(stringResource(R.string.delete_template_message, state.name)) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    state.templateId?.let { viewModel.deleteTemplate(it) }
                    viewModel.back()
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun EditorFieldCard(
    index: Int,
    field: EditorField,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canRemove: Boolean,
    onLabel: (String) -> Unit,
    onDefault: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    SectionCard {
        Column(Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.field_n, index + 1),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onMoveUp, enabled = canMoveUp) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = stringResource(R.string.move_up))
                }
                IconButton(onClick = onMoveDown, enabled = canMoveDown) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.move_down),
                    )
                }
                IconButton(onClick = onRemove, enabled = canRemove) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.remove_field))
                }
            }
            Column(
                Modifier.padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = field.label,
                    onValueChange = onLabel,
                    label = { Text(stringResource(R.string.field_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = field.defaultText,
                    onValueChange = onDefault,
                    label = { Text(stringResource(R.string.field_default)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
