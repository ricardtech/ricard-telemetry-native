package com.ricardtech.telemetry.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ricardtech.telemetry.BuildConfig
import com.ricardtech.telemetry.data.model.S3ExportConfig
import com.ricardtech.telemetry.ui.components.*
import com.ricardtech.telemetry.ui.theme.DangerRed
import com.ricardtech.telemetry.ui.theme.PrimaryBlue
import com.ricardtech.telemetry.ui.theme.SuccessGreen
import com.ricardtech.telemetry.viewmodel.TelemetryUiState

enum class MoreSubScreen {
    MENU,
    DASHBOARD,
    ANALYTICS,
    USAGE,
    MONITORS,
    LIVE,
    SESSIONS,
    FUNNELS,
    EXPORT,
    INSTRUCTIONS,
    SETTINGS
}

@Composable
fun MoreHubScreen(
    state: TelemetryUiState,
    subScreen: MoreSubScreen,
    onNavigateSub: (MoreSubScreen) -> Unit,
    onRequireAppForSection: (MoreSubScreen) -> Unit,
    onOpenTimeline: (String) -> Unit,
    onRenameApp: (String, String) -> Unit,
    onDeleteApp: (String) -> Unit,
    onAddShare: (String, String) -> Unit,
    onRemoveShare: (String, String) -> Unit,
    onSaveS3: (String, S3ExportConfig) -> Unit,
    onSyncS3: (String) -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit
) {
    when (subScreen) {
        MoreSubScreen.MENU -> MoreMenuCards(
            state = state,
            onNavigateSub = onNavigateSub,
            onRequireAppForSection = onRequireAppForSection,
            onCheckUpdates = onCheckUpdates,
            onToggleTheme = onToggleTheme,
            onLogout = onLogout
        )
        MoreSubScreen.DASHBOARD -> SubScreenScaffold("Painel do Aplicativo", { onNavigateSub(MoreSubScreen.MENU) }) {
            AnalyticsSubContent(state)
        }
        MoreSubScreen.ANALYTICS -> SubScreenScaffold("Análise Detalhada", { onNavigateSub(MoreSubScreen.MENU) }) {
            AnalyticsSubContent(state)
        }
        MoreSubScreen.USAGE -> SubScreenScaffold("Uso & Banda", { onNavigateSub(MoreSubScreen.MENU) }) {
            UsageSubContent(state)
        }
        MoreSubScreen.MONITORS -> SubScreenScaffold("Monitores e Alertas", { onNavigateSub(MoreSubScreen.MENU) }) {
            MonitorsSubContent(state)
        }
        MoreSubScreen.LIVE -> SubScreenScaffold("Visualização ao Vivo", { onNavigateSub(MoreSubScreen.MENU) }) {
            LiveSubContent(state, onOpenTimeline)
        }
        MoreSubScreen.SESSIONS -> SubScreenScaffold("Usuários e Sessões", { onNavigateSub(MoreSubScreen.MENU) }) {
            SessionsSubContent(state, onOpenTimeline)
        }
        MoreSubScreen.FUNNELS -> SubScreenScaffold("Funis de Conversão", { onNavigateSub(MoreSubScreen.MENU) }) {
            FunnelsSubContent(state)
        }
        MoreSubScreen.EXPORT -> SubScreenScaffold("Exportar Dados", { onNavigateSub(MoreSubScreen.MENU) }) {
            ExportSubContent(state, onSaveS3, onSyncS3)
        }
        MoreSubScreen.INSTRUCTIONS -> SubScreenScaffold("Instruções & SDK", { onNavigateSub(MoreSubScreen.MENU) }) {
            InstructionsSubContent(state)
        }
        MoreSubScreen.SETTINGS -> SubScreenScaffold("Configurações", { onNavigateSub(MoreSubScreen.MENU) }) {
            SettingsSubContent(
                state = state,
                onRenameApp = onRenameApp,
                onDeleteApp = { id ->
                    onDeleteApp(id)
                    onNavigateSub(MoreSubScreen.MENU)
                },
                onAddShare = onAddShare,
                onRemoveShare = onRemoveShare,
                onCheckUpdates = onCheckUpdates,
                onToggleTheme = onToggleTheme,
                onLogout = onLogout
            )
        }
    }
}

@Composable
private fun SubScreenScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

@Composable
private fun MoreMenuCards(
    state: TelemetryUiState,
    onNavigateSub: (MoreSubScreen) -> Unit,
    onRequireAppForSection: (MoreSubScreen) -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit
) {
    fun openAppScoped(target: MoreSubScreen) {
        if (state.selectedAppId.isBlank()) onRequireAppForSection(target)
        else onNavigateSub(target)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Menu Completo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "Logado como ${state.user?.name ?: "—"} (${state.user?.email ?: "—"})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Text(
                "OBSERVABILIDADE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuActionCard("Análise", "Países, SO, versões e eventos", Icons.Default.Analytics, Modifier.weight(1f)) {
                    onNavigateSub(MoreSubScreen.ANALYTICS)
                }
                MenuActionCard("Uso", "Banda API e métricas mensais", Icons.Default.Speed, Modifier.weight(1f)) {
                    onNavigateSub(MoreSubScreen.USAGE)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuActionCard("Monitores", "${state.monitors.size} monitores · ${state.alerts.size} alertas", Icons.Default.Notifications, Modifier.weight(1f)) {
                    onNavigateSub(MoreSubScreen.MONITORS)
                }
                MenuActionCard("Painel", "Métricas detalhadas do app", Icons.Default.Dashboard, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.DASHBOARD)
                }
            }
        }

        item {
            Text(
                "APLICATIVO",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuActionCard("Ao Vivo", "${state.liveSessions.size} sessões ativas", Icons.Default.Sensors, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.LIVE)
                }
                MenuActionCard("Usuários & Sessões", "Histórico em cards", Icons.Default.People, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.SESSIONS)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuActionCard("Funis de Conversão", "Etapas e taxa de conversão", Icons.Default.FilterAlt, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.FUNNELS)
                }
                MenuActionCard("Exportar", "CSV e sincronia RustFS/S3", Icons.Default.Download, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.EXPORT)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MenuActionCard("Instruções (SDK)", "App Key, Web & Kotlin SDK", Icons.Default.Code, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.INSTRUCTIONS)
                }
                MenuActionCard("Configurações", "App Key, equipe e updates", Icons.Default.Settings, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.SETTINGS)
                }
            }
        }

        item {
            Text(
                "SISTEMA",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            MenuListTile(
                title = "Verificar Atualizações",
                subtitle = if (state.checkingUpdate) "Consultando Loja de APK..." else "Versão instalada: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                icon = Icons.Default.SystemUpdate,
                onClick = onCheckUpdates
            )
        }

        item {
            MenuListTile(
                title = if (state.darkMode) "Tema: Escuro (Appwrite)" else "Tema: Claro",
                subtitle = "Toque para alternar a aparência",
                icon = if (state.darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                onClick = onToggleTheme
            )
        }

        item {
            MenuListTile(
                title = "Sair da conta",
                subtitle = "Encerrar sessão neste dispositivo",
                icon = Icons.AutoMirrored.Filled.ExitToApp,
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun MenuActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MenuListTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AnalyticsSubContent(state: TelemetryUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.engagement?.let { eng ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard("Duração Média", formatDuration(eng.avgSessionDuration.toLong()), modifier = Modifier.weight(1f))
                    KpiCard("Eventos / Sessão", String.format("%.1f", eng.avgEventsPerSession), modifier = Modifier.weight(1f))
                }
            }
        }
        item { TopListCard("Principais Eventos", state.topEvents.map { it.name to it.value.toLong() }) }
        item { TopListCard("Sistemas Operacionais", state.topOs.map { it.name to it.value.toLong() }) }
        item { TopListCard("Versões do Aplicativo", state.topAppVersions.map { it.name to it.value.toLong() }) }
        item { TopListCard("Países", state.topCountries.map { "${countryFlagEmoji(it.name)} ${it.name}" to it.value.toLong() }) }
        item {
            TopListCard(
                "Dispositivos Detalhados",
                state.topDevices.map { "${it.deviceModel.ifBlank { "Desconhecido" }} · ${it.osName} ${it.osVersion}" to it.count }
            )
        }
    }
}

@Composable
private fun UsageSubContent(state: TelemetryUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Banda Total", formatBytes(state.totalBandwidthBytes), modifier = Modifier.weight(1f))
                KpiCard("Requisições", state.totalRequests.toString(), modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Eventos", state.totalEvents.toString(), modifier = Modifier.weight(1f))
                KpiCard("Sessões", state.totalSessions.toString(), modifier = Modifier.weight(1f))
            }
        }
        item { TopListCard("Consumo por Aplicativo (Eventos)", state.appSummaries.map { it.name to it.events }) }
    }
}

@Composable
private fun FunnelsSubContent(state: TelemetryUiState) {
    val events = state.topEvents
    var selectedSteps by remember(events) {
        mutableStateOf(events.take(3).map { it.name })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Selecione os eventos na ordem do funil para calcular a conversão:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                events.take(10).forEach { ev ->
                    val chosen = selectedSteps.contains(ev.name)
                    FilterChip(
                        selected = chosen,
                        onClick = {
                            selectedSteps = if (chosen && selectedSteps.size > 2) {
                                selectedSteps - ev.name
                            } else if (!chosen) {
                                selectedSteps + ev.name
                            } else selectedSteps
                        },
                        label = { Text(ev.name) }
                    )
                }
            }
        }

        if (selectedSteps.isEmpty()) {
            item {
                Text("Sem eventos suficientes no período.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            val map = events.associate { it.name to it.value.toLong() }
            var prev = Long.MAX_VALUE
            val firstCount = (map[selectedSteps.first()] ?: 1L).coerceAtLeast(1L)
            items(selectedSteps.indices.toList()) { idx ->
                val stepName = selectedSteps[idx]
                val raw = map[stepName] ?: 0L
                val count = if (idx == 0) raw else minOf(prev, raw)
                prev = count
                val pct = (count.toFloat() / firstCount.toFloat()).coerceIn(0f, 1f)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${idx + 1}. $stepName", fontWeight = FontWeight.Bold)
                            Text("${(pct * 100).toInt()}% ($count)", fontFamily = FontFamily.Monospace, color = PrimaryBlue)
                        }
                        LinearProgressIndicator(
                            progress = { pct },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                            color = PrimaryBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExportSubContent(
    state: TelemetryUiState,
    onSaveS3: (String, S3ExportConfig) -> Unit,
    onSyncS3: (String) -> Unit
) {
    val context = LocalContext.current
    val app = state.selectedApp ?: return
    var endpoint by remember(app.id, state.s3Config) { mutableStateOf(state.s3Config.s3Endpoint) }
    var bucket by remember(app.id, state.s3Config) { mutableStateOf(state.s3Config.s3Bucket) }
    var accessKey by remember(app.id, state.s3Config) { mutableStateOf(state.s3Config.s3AccessKey) }
    var secretKey by remember(app.id, state.s3Config) { mutableStateOf(state.s3Config.s3SecretKey) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Exportação Direta CSV", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = {
                            val url = "${state.baseUrl}api/_export/download?appId=${Uri.encode(app.id)}"
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Baixar CSV de Eventos")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sincronização RustFS / S3", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("Endpoint S3") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bucket, onValueChange = { bucket = it }, label = { Text("Bucket") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = accessKey, onValueChange = { accessKey = it }, label = { Text("Access Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = secretKey, onValueChange = { secretKey = it }, label = { Text("Secret Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onSaveS3(app.id, state.s3Config.copy(s3Endpoint = endpoint, s3Bucket = bucket, s3AccessKey = accessKey, s3SecretKey = secretKey))
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Salvar S3") }
                        Button(
                            onClick = { onSyncS3(app.id) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Sincronizar") }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructionsSubContent(state: TelemetryUiState) {
    val app = state.selectedApp ?: return
    val clipboard = LocalClipboardManager.current
    val webSnippet = """<script>
fetch('${state.baseUrl}api/v0/event', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json', 'App-Key': '${app.appKey}' },
  body: JSON.stringify({ eventName: 'page_view', systemProps: { osName: 'Web', sdkVersion: 'aptabase-web@ricardtech' }, props: {} })
});
</script>"""
    val kotlinSnippet = """AptabaseTracker.init(context, appKey = "${app.appKey}", host = "${state.baseUrl.trimEnd('/')}")
AptabaseTracker.trackEvent("app_open")"""

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SnippetCard("Web (HTML / JavaScript)", webSnippet) {
                clipboard.setText(AnnotatedString(webSnippet))
            }
        }
        item {
            SnippetCard("Android (Kotlin)", kotlinSnippet) {
                clipboard.setText(AnnotatedString(kotlinSnippet))
            }
        }
    }
}

@Composable
private fun SnippetCard(title: String, code: String, onCopy: () -> Unit) {
    var copied by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onCopy(); copied = true }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (copied) "Copiado!" else "Copiar")
                }
            }
            Text(
                text = code,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            )
        }
    }
}

@Composable
private fun TopListCard(title: String, rows: List<Pair<String, Long>>) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            if (rows.isEmpty()) {
                Text("Sem dados no período.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                rows.take(8).forEach { (label, count) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(count.toString(), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveSubContent(state: TelemetryUiState, onOpenTimeline: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.liveSessions.isEmpty()) {
            item {
                Text("Nenhuma sessão ativa agora.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(state.liveSessions, key = { it.id }) { s ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenTimeline(s.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.userName?.takeIf { it.isNotBlank() } ?: s.id, fontWeight = FontWeight.Bold)
                        Text(
                            "${countryFlagEmoji(s.countryCode)} ${s.regionName} · ${s.deviceModel} (${s.osName} ${s.osVersion})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("${s.eventsCount} eventos · ${formatDuration(s.duration)}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionsSubContent(state: TelemetryUiState, onOpenTimeline: (String) -> Unit) {
    val itemsList = state.historicalSessions?.items ?: emptyList()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (itemsList.isEmpty()) {
            item {
                Text("Nenhuma sessão encontrada.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(itemsList, key = { it.id }) { s ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenTimeline(s.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.userName?.takeIf { it.isNotBlank() } ?: "Anônimo (${s.id.take(8)})", fontWeight = FontWeight.SemiBold)
                            if (s.appVersion.isNotBlank()) {
                                Text("v${s.appVersion}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Text(
                            "${countryFlagEmoji(s.countryCode)} ${s.regionName} · ${s.osName} ${s.osVersion}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${formatIsoDateBr(s.startedAt)} · ${s.eventsCount} eventos · ${formatDuration(s.duration)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonitorsSubContent(state: TelemetryUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.monitors.isEmpty() && state.alerts.isEmpty()) {
            item {
                Text("Nenhum monitor ou alerta configurado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(state.monitors, key = { "m_${it.id}" }) { mon ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mon.name, fontWeight = FontWeight.SemiBold)
                            Text(mon.url, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("${mon.latencyMs}ms", color = if (mon.status == "up") SuccessGreen else DangerRed, fontFamily = FontFamily.Monospace)
                    }
                }
            }
            items(state.alerts, key = { "a_${it.id}" }) { rule ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(rule.name, fontWeight = FontWeight.SemiBold)
                            Text("${rule.metric} >= ${rule.threshold}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(if (rule.enabled) "Ativo" else "Pausado", color = if (rule.enabled) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSubContent(
    state: TelemetryUiState,
    onRenameApp: (String, String) -> Unit,
    onDeleteApp: (String) -> Unit,
    onAddShare: (String, String) -> Unit,
    onRemoveShare: (String, String) -> Unit,
    onCheckUpdates: () -> Unit,
    onToggleTheme: () -> Unit,
    onLogout: () -> Unit
) {
    val app = state.selectedApp
    val clipboard = LocalClipboardManager.current
    var nameInput by remember(app?.id) { mutableStateOf(app?.name ?: "") }
    var shareEmail by remember { mutableStateOf("") }
    var copiedKey by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (app != null) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Geral & App Key", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.appKey, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = {
                                clipboard.setText(AnnotatedString(app.appKey))
                                copiedKey = true
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (copiedKey) "Copiada!" else "Copiar")
                            }
                        }

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Nome do Aplicativo") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { if (nameInput.trim().length >= 2) onRenameApp(app.id, nameInput) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Salvar Alterações")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Compartilhamento", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = shareEmail,
                                onValueChange = { shareEmail = it },
                                label = { Text("E-mail do colaborador") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                if (shareEmail.contains("@")) {
                                    onAddShare(app.id, shareEmail)
                                    shareEmail = ""
                                }
                            }) { Text("Adicionar") }
                        }
                        state.shares.forEach { sh ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(sh.email, style = MaterialTheme.typography.bodySmall)
                                IconButton(onClick = { onRemoveShare(app.id, sh.email) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remover", tint = DangerRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Atualizações & Sistema", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Servidor: ${state.baseUrl}", style = MaterialTheme.typography.bodySmall)
                    Text("Backend Aptabase: ${state.serverVersion}", style = MaterialTheme.typography.bodySmall)
                    Text("APK Nativo: v${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onCheckUpdates,
                        enabled = !state.checkingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (state.checkingUpdate) "Verificando..." else "Verificar Atualizações (Loja de APK)")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onToggleTheme, modifier = Modifier.weight(1f)) {
                            Text(if (state.darkMode) "Tema Claro" else "Tema Escuro")
                        }
                        OutlinedButton(onClick = onLogout, modifier = Modifier.weight(1f)) {
                            Text("Sair")
                        }
                    }
                }
            }
        }

        if (app != null) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = DangerRed.copy(alpha = 0.08f)),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Zona de Perigo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = DangerRed)
                        Text("Excluir este aplicativo remove permanentemente o acesso e a App Key.", style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = { confirmDelete = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Excluir Aplicativo")
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete && app != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Confirmar exclusão") },
            text = { Text("Tem certeza que deseja excluir '${app.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteApp(app.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
            }
        )
    }
}
