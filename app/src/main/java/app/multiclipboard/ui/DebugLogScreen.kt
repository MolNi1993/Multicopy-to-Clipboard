package app.multiclipboard.ui

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import app.multiclipboard.MainViewModel
import app.multiclipboard.R
import app.multiclipboard.core.DebugLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SHOWN_BYTES = 150_000

private class LogContent(val lines: List<String>, val truncated: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugLogScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var content by remember { mutableStateOf<LogContent?>(null) }

    fun reload() {
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val (text, truncated) = DebugLog.readTail(SHOWN_BYTES)
                LogContent(if (text.isEmpty()) emptyList() else text.trimEnd('\n').split('\n'), truncated)
            }
            withContext(Dispatchers.Main) {
                content = loaded
                if (loaded.lines.isNotEmpty()) listState.scrollToItem(loaded.lines.lastIndex)
            }
        }
    }

    LaunchedEffect(Unit) { reload() }

    val active by produceState(
        initialValue = DebugLog.isActive(),
        viewModel.logMinutes, viewModel.logPermanent, viewModel.logManual,
    ) {
        while (true) {
            value = DebugLog.isActive()
            delay(1000)
        }
    }

    val saver = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) { exportLog(context, uri) }
                DebugLog.d("DebugLogScreen", "log saved to a file: ok=$ok")
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        if (ok) R.string.log_saved else R.string.save_failed,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
        }
    }

    val isEmpty = content?.lines?.isEmpty() ?: true

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.debug_log), maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = { BackButton { viewModel.back() } },
                actions = {
                    IconButton(onClick = { reload() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.refresh))
                    }
                    IconButton(onClick = { shareLog(context) }, enabled = !isEmpty) {
                        Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.share))
                    }
                    IconButton(
                        onClick = {
                            DebugLog.clear()
                            Toast.makeText(context, R.string.log_deleted, Toast.LENGTH_SHORT).show()
                            reload()
                        },
                        enabled = !isEmpty,
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete_log))
                    }
                },
            )
        },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            Column(
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(if (active) R.string.log_active else R.string.log_inactive),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    stringResource(R.string.log_privacy_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { saver.launch(exportFileName()) },
                        enabled = !isEmpty,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(painterResource(R.drawable.ic_save), contentDescription = null)
                        Text(
                            stringResource(R.string.save_file),
                            modifier = Modifier.padding(start = 8.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (content?.truncated == true) {
                    Text(
                        stringResource(R.string.log_tail_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            val lines = content?.lines.orEmpty()
            if (content != null && lines.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(R.string.log_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                // The log is technical English text, so it always runs left to right.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 24.dp),
                    ) {
                        items(lines) { line ->
                            Text(
                                line,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun exportFileName(): String =
    "clipboard-debug-log_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".txt"

private fun exportLog(context: Context, target: Uri): Boolean {
    DebugLog.flush()
    val source = DebugLog.logFile() ?: return false
    return try {
        context.contentResolver.openOutputStream(target)?.use { output ->
            if (source.isFile) source.inputStream().use { it.copyTo(output) }
        } != null
    } catch (e: Exception) {
        DebugLog.e("DebugLogScreen", "export failed", e)
        false
    }
}

private fun shareLog(context: Context) {
    DebugLog.flush()
    val source = DebugLog.logFile()
    if (source == null || !source.isFile || source.length() == 0L) {
        Toast.makeText(context, R.string.log_empty, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", source)
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        send.clipData = ClipData.newRawUri(source.name, uri)
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share)))
        DebugLog.d("DebugLogScreen", "log shared")
    } catch (e: Exception) {
        DebugLog.e("DebugLogScreen", "sharing failed", e)
        Toast.makeText(context, R.string.save_failed, Toast.LENGTH_SHORT).show()
    }
}
