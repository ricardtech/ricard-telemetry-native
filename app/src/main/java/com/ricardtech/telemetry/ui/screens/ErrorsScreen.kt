package com.ricardtech.telemetry.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ricardtech.telemetry.data.model.ErrorItem
import com.ricardtech.telemetry.ui.components.formatIsoDateBr
import com.ricardtech.telemetry.ui.theme.DangerRed
import com.ricardtech.telemetry.ui.theme.WarningAmber
import com.ricardtech.telemetry.viewmodel.TelemetryUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ErrorsScreen(
    state: TelemetryUiState,
    onOpenError: (ErrorItem) -> Unit,
    onCloseError: () -> Unit,
    onOpenSessionTimeline: (String) -> Unit
) {
    var severityFilter by remember { mutableStateOf("all") }
    val filtered = remember(state.errors, severityFilter) {
        if (severityFilter == "all") state.errors
        else state.errors.filter { it.severity.lowercase().contains(severityFilter) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Erros e Falhas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size} ocorrências encontradas (toque para detalhes)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "all" to "Todos",
                    "fatal" to "Fatal / Crítico",
                    "error" to "Erro",
                    "warn" to "Aviso"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = severityFilter == key,
                        onClick = { severityFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "Nenhum erro registrado no filtro atual.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { "${it.errorId}_${it.timestamp}" }) { err ->
                val sevColor = severityColor(err.severity)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenError(err) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = sevColor, modifier = Modifier.size(16.dp))
                                Text(
                                    text = err.errorType.ifBlank { "Erro" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = sevColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, sevColor.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = err.severity.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sevColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Text(
                            text = err.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${err.osName} ${err.osVersion ?: ""} · v${err.appVersion}".trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatIsoDateBr(err.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    state.selectedError?.let { err ->
        ErrorDetailBottomSheet(
            error = err,
            loading = state.errorDetailLoading,
            onDismiss = onCloseError,
            onOpenSession = { sid ->
                onCloseError()
                onOpenSessionTimeline(sid)
            }
        )
    }
}

private fun severityColor(sev: String): Color {
    val s = sev.lowercase()
    return when {
        s.contains("fatal") || s.contains("critical") -> DangerRed
        s.contains("warn") -> WarningAmber
        else -> Color(0xFFFB7185)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ErrorDetailBottomSheet(
    error: ErrorItem,
    loading: Boolean,
    onDismiss: () -> Unit,
    onOpenSession: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var copiedMsg by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = error.errorType.ifBlank { "Detalhes do Erro" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = error.severity.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = severityColor(error.severity),
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${formatIsoDateBr(error.timestamp)} · ${error.osName} ${error.osVersion ?: ""} · v${error.appVersion}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!error.sdkVersion.isNullOrBlank()) {
                Text(
                    text = "Biblioteca: ${error.sdkVersion}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Mensagem Completa", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(error.errorMessage))
                            copiedMsg = true
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (copiedMsg) "Copiado!" else "Copiar")
                        }
                    }
                    Text(
                        text = error.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (!error.stackTrace.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Rastreamento de Pilha", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(error.stackTrace))
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copiar")
                            }
                        }
                        Text(
                            text = error.stackTrace,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }

            if (!error.sessionId.isNullOrBlank()) {
                Button(
                    onClick = { onOpenSession(error.sessionId) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Timeline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver Sessão na Linha do Tempo")
                }
            }
        }
    }
}
