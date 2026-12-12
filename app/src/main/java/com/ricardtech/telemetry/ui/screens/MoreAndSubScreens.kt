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
import com.ricardtech.telemetry.data.model.AppAlertsConfig
import com.ricardtech.telemetry.data.model.S3ExportConfig
import com.ricardtech.telemetry.ui.components.*
import com.ricardtech.telemetry.ui.theme.DangerRed
import com.ricardtech.telemetry.ui.theme.PrimaryBlue
import com.ricardtech.telemetry.ui.theme.SuccessGreen
import com.ricardtech.telemetry.viewmodel.PeriodFilter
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
    onCreateMonitor: (String, String, Long) -> Unit,
    onDeleteMonitor: (Long) -> Unit,
    onOpenMonitorHistory: (Long) -> Unit,
    onSaveAlerts: (String, AppAlertsConfig) -> Unit,
    onTestTelegram: (String) -> Unit,
    onTestWhatsgo: (String) -> Unit,
    onSelectPeriod: (PeriodFilter) -> Unit,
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
            DashboardSubContent(state)
        }
        MoreSubScreen.ANALYTICS -> SubScreenScaffold("Análise Detalhada", { onNavigateSub(MoreSubScreen.MENU) }) {
            AnalyticsSubContent(state)
        }
        MoreSubScreen.USAGE -> SubScreenScaffold("Uso", { onNavigateSub(MoreSubScreen.MENU) }) {
            UsageSubContent(state, onSelectPeriod)
        }
        MoreSubScreen.MONITORS -> SubScreenScaffold("Monitores e Alertas", { onNavigateSub(MoreSubScreen.MENU) }) {
            MonitorsSubContent(state, onCreateMonitor, onDeleteMonitor, onOpenMonitorHistory)
        }
        MoreSubScreen.LIVE -> SubScreenScaffold("Visualização ao Vivo", { onNavigateSub(MoreSubScreen.MENU) }) {
            LiveSubContent(state, onOpenTimeline)
        }
        MoreSubScreen.SESSIONS -> SubScreenScaffold("Usuários e Sessões", { onNavigateSub(MoreSubScreen.MENU) }) {
            SessionsSubContent(state, onOpenTimeline)
        }
        MoreSubScreen.FUNNELS -> SubScreenScaffold("Funis de Conversão", { onNavigateSub(MoreSubScreen.MENU) }) {
            FunnelsSubContent(state, onSelectPeriod)
        }
        MoreSubScreen.EXPORT -> SubScreenScaffold("Exportar Dados", { onNavigateSub(MoreSubScreen.MENU) }) {
            ExportSubContent(state, onSaveS3, onSyncS3)
        }
        MoreSubScreen.INSTRUCTIONS -> SubScreenScaffold("Instruções de Integração", { onNavigateSub(MoreSubScreen.MENU) }) {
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
                onSaveAlerts = onSaveAlerts,
                onTestTelegram = onTestTelegram,
                onTestWhatsgo = onTestWhatsgo,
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
                MenuActionCard("Instruções", "Chave do app, Web e Kotlin", Icons.Default.Code, Modifier.weight(1f)) {
                    openAppScoped(MoreSubScreen.INSTRUCTIONS)
                }
                MenuActionCard("Configurações", "Chave, equipe e atualizações", Icons.Default.Settings, Modifier.weight(1f)) {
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
                subtitle = if (state.checkingUpdate) "Consultando Loja de Aplicativos..." else "Versão instalada: v${BuildConfig.VERSION_NAME} (Código ${BuildConfig.VERSION_CODE})",
                icon = Icons.Default.SystemUpdate,
                onClick = onCheckUpdates
            )
        }

        item {
            MenuListTile(
                title = if (state.darkMode) "Tema: Escuro" else "Tema: Claro",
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
                state.topDevices.map {
                    "${it.name.ifBlank { "Desconhecido" }} (${it.devices} apar. · ${it.sessions} sessões)" to it.events
                }
            )
        }
    }
}

@Composable
private fun UsageSubContent(
    state: TelemetryUiState,
    onSelectPeriod: (PeriodFilter) -> Unit
) {
    var resourceTab by remember { mutableStateOf("eventos") }
    var bwPage by remember(state.selectedAppId, state.bandwidthRows.size) { mutableStateOf(1) }
    val bwPageSize = 15
    val bwTotalPages = ((state.bandwidthRows.size + bwPageSize - 1) / bwPageSize).coerceAtLeast(1)
    val pagedBw = state.bandwidthRows.drop((bwPage - 1) * bwPageSize).take(bwPageSize)

    val resourceTabs = listOf(
        "eventos" to "Eventos",
        "sistemas" to "Sistemas",
        "versoes" to "Versões",
        "paises" to "Países",
        "dispositivos" to "Dispositivos"
    )

    val currentRows: List<Pair<String, Long>> = when (resourceTab) {
        "eventos" -> state.topEvents.take(15).map { it.name to it.value.toLong() }
        "sistemas" -> state.topOs.take(15).map { it.name to it.value.toLong() }
        "versoes" -> state.topAppVersions.take(15).map { it.name to it.value.toLong() }
        "paises" -> state.topCountries.take(15).map { "${countryFlagEmoji(it.name)} ${it.name}" to it.value.toLong() }
        else -> state.topDevices.take(15).map { "${it.name} (${it.devices} ap.)" to it.events }
    }
    val emptyLabel = when (resourceTab) {
        "eventos" -> "Nenhum evento no período."
        "sistemas" -> "Nenhum sistema operacional no período."
        "versoes" -> "Nenhuma versão de app no período."
        "paises" -> "Nenhum país no período."
        else -> "Nenhum dispositivo no período."
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    PeriodFilter.H24 to "Últimas 24h",
                    PeriodFilter.D7 to "Últimos 7 dias",
                    PeriodFilter.D30 to "Últimos 30 dias",
                    PeriodFilter.ALL to "Todo o período"
                ).forEach { (p, lbl) ->
                    FilterChip(
                        selected = state.period == p,
                        onClick = { onSelectPeriod(p) },
                        label = { Text(lbl, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Usuários", state.totalUsers.toString(), modifier = Modifier.weight(1f))
                KpiCard("Sessões", state.totalSessions.toString(), modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Eventos", state.totalEvents.toString(), modifier = Modifier.weight(1f))
                KpiCard("Duração média", formatDuration(state.usageDurationSeconds.toLong()), modifier = Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Recursos por categoria", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        resourceTabs.forEach { (id, lbl) ->
                            FilterChip(
                                selected = resourceTab == id,
                                onClick = { resourceTab = id },
                                label = { Text(lbl, maxLines = 1, softWrap = false) }
                            )
                        }
                    }

                    if (currentRows.isEmpty()) {
                        Text(
                            text = emptyLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        val maxVal = currentRows.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L
                        currentRows.forEach { (label, value) ->
                            val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    Text(
                                        text = value.toString(),
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)),
                                    color = PrimaryBlue
                                )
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Consumo de Banda HTTP (por hora)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (pagedBw.isEmpty()) {
                        Text(
                            "Sem registros de banda ainda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Hora", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.4f))
                            Text("Req.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.7f))
                            Text("Ent. (KB)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                            Text("Saída (KB)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        pagedBw.forEach { row ->
                            val formattedHour = if (row.bucketHour.isNotBlank()) formatIsoDateBr(row.bucketHour) else "—"
                            val inKb = String.format(java.util.Locale.US, "%.1f", row.inboundBytes / 1024.0)
                            val outKb = String.format(java.util.Locale.US, "%.1f", row.outboundBytes / 1024.0)
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(formattedHour, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1.4f).padding(end = 4.dp))
                                Text(row.requestsCount.toString(), style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(0.7f))
                                Text(inKb, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(0.9f))
                                Text(outKb, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(0.9f))
                            }
                        }
                        if (bwTotalPages > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Página $bwPage de $bwTotalPages", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { if (bwPage > 1) bwPage-- }, enabled = bwPage > 1) { Text("Anterior") }
                                    OutlinedButton(onClick = { if (bwPage < bwTotalPages) bwPage++ }, enabled = bwPage < bwTotalPages) { Text("Próxima") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class FunnelStepData(
    val name: String,
    val count: Long,
    val totalConversion: Double,
    val stepConversion: Double,
    val dropRate: Double
)

@Composable
private fun FunnelsSubContent(
    state: TelemetryUiState,
    onSelectPeriod: (PeriodFilter) -> Unit
) {
    val events = state.topEvents
    val eventNamesKey = remember(state.selectedAppId, events) {
        "${state.selectedAppId}:${events.joinToString("|") { it.name }}"
    }
    var selectedSteps by remember(eventNamesKey) {
        mutableStateOf(events.take(3).map { it.name })
    }
    var openStepDropdown by remember { mutableStateOf<Int?>(null) }

    val stepsData = remember(selectedSteps, events) {
        if (selectedSteps.isEmpty()) return@remember emptyList()
        val countsMap = events.associate { it.name to it.value.toLong() }
        val first = (countsMap[selectedSteps.first()] ?: 0L).coerceAtLeast(1L)
        var prev = Long.MAX_VALUE
        selectedSteps.mapIndexed { idx, name ->
            val raw = countsMap[name] ?: 0L
            val count = if (idx == 0) raw else minOf(prev, raw)
            val totalConv = (count.toDouble() / first.toDouble()) * 100.0
            val stepConv = if (idx == 0) 100.0 else if (prev > 0L) (count.toDouble() / prev.toDouble()) * 100.0 else 0.0
            val drop = if (idx == 0) 0.0 else (100.0 - stepConv).coerceAtLeast(0.0)
            prev = count
            FunnelStepData(name, count, totalConv, stepConv, drop)
        }
    }
    val biggestDrop = stepsData.drop(1).filter { it.dropRate > 0.0 }.maxByOrNull { it.dropRate }
    val appName = state.selectedApp?.name ?: "App"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    PeriodFilter.H24 to "Últimas 24h",
                    PeriodFilter.D7 to "Últimos 7 dias",
                    PeriodFilter.D30 to "Últimos 30 dias"
                ).forEach { (p, lbl) ->
                    FilterChip(
                        selected = state.period == p,
                        onClick = { onSelectPeriod(p) },
                        label = { Text(lbl, maxLines = 1, softWrap = false) }
                    )
                }
            }
        }

        item {
            val overallPct = if (stepsData.size >= 2) String.format(java.util.Locale.US, "%.1f%%", stepsData.last().totalConversion) else "0.0%"
            val entries = stepsData.firstOrNull()?.count ?: 0L
            val completed = if (stepsData.size >= 2) stepsData.last().count else 0L
            val dropText = biggestDrop?.let { "${it.name} (-${String.format(java.util.Locale.US, "%.1f", it.dropRate)}%)" } ?: "Nenhum abandono"

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard("Taxa Geral de Conversão", overallPct, "do 1º ao último passo", modifier = Modifier.weight(1f))
                    KpiCard("Entradas no Funil", entries.toString(), "iniciaram o fluxo", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard("Fluxos Concluídos", completed.toString(), "atingiram a meta final", modifier = Modifier.weight(1f))
                    KpiCard("Maior Abandono", dropText, modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Definição das Etapas do Funil", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Escolha os eventos na ordem em que o usuário deve realizá-los",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        Text("Sugestões Rápidas:", style = MaterialTheme.typography.labelSmall, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                        AssistChip(
                            onClick = { selectedSteps = events.take(3).map { it.name } },
                            label = { Text("Fluxo Principal ($appName)", maxLines = 1, softWrap = false) }
                        )
                    }

                    if (events.isEmpty()) {
                        Text("Nenhum evento registrado no período para selecionar.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        selectedSteps.forEachIndexed { idx, currentStep ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Etapa ${idx + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                        if (selectedSteps.size > 2) {
                                            IconButton(
                                                onClick = {
                                                    selectedSteps = selectedSteps.filterIndexed { i, _ -> i != idx }
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remover etapa", tint = DangerRed, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Box {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { openStepDropdown = idx }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = currentStep,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = openStepDropdown == idx,
                                            onDismissRequest = { openStepDropdown = null },
                                            modifier = Modifier.heightIn(max = 320.dp)
                                        ) {
                                            events.forEach { ev ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            "${ev.name} (${ev.value.toLong()})",
                                                            fontWeight = if (ev.name == currentStep) FontWeight.Bold else FontWeight.Normal,
                                                            color = if (ev.name == currentStep) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedSteps = selectedSteps.mapIndexed { i, old -> if (i == idx) ev.name else old }
                                                        openStepDropdown = null
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedSteps.size < events.size) {
                            OutlinedButton(
                                onClick = {
                                    val next = events.firstOrNull { !selectedSteps.contains(it.name) } ?: events.last()
                                    selectedSteps = selectedSteps + next.name
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Adicionar Etapa")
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Progressão de Usuários por Etapa", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (stepsData.isEmpty()) {
                        Text("Sem eventos suficientes para calcular funis neste período.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        stepsData.forEachIndexed { idx, step ->
                            if (idx > 0) {
                                Text(
                                    text = "↓ ${String.format(java.util.Locale.US, "%.1f", step.stepConversion)}% continuaram",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${step.name}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                                    )
                                    Text(
                                        text = "${step.count} (${String.format(java.util.Locale.US, "%.1f", step.totalConversion)}%)",
                                        fontFamily = FontFamily.Monospace,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PrimaryBlue,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (step.totalConversion / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        if (stepsData.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Detalhamento Numérico do Funil", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        stepsData.forEachIndexed { idx, step ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("#${idx + 1} · ${step.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Usuários: ${step.count}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Etapa: ${String.format(java.util.Locale.US, "%.1f", step.stepConversion)}%", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                        Text("Abandono: ${String.format(java.util.Locale.US, "%.1f", step.dropRate)}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Total: ${String.format(java.util.Locale.US, "%.1f", step.totalConversion)}%", style = MaterialTheme.typography.labelSmall, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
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
                    OutlinedTextField(value = endpoint, onValueChange = { endpoint = it }, label = { Text("Endereço do Servidor S3") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bucket, onValueChange = { bucket = it }, label = { Text("Repositório (Bucket)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = accessKey, onValueChange = { accessKey = it }, label = { Text("Chave de Acesso") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = secretKey, onValueChange = { secretKey = it }, label = { Text("Chave Secreta") }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
    val itemsList = state.activities?.items ?: emptyList()
    var osFilter by remember { mutableStateOf("") }
    val osOptions = remember(itemsList) { itemsList.map { it.osName }.filter { it.isNotBlank() }.distinct() }
    val filtered = remember(itemsList, osFilter) {
        if (osFilter.isBlank()) itemsList else itemsList.filter { it.osName == osFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (osOptions.isNotEmpty()) {
            item {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = osFilter.isBlank(), onClick = { osFilter = "" }, label = { Text("Todos os SOs") })
                    osOptions.forEach { os ->
                        FilterChip(selected = osFilter == os, onClick = { osFilter = os }, label = { Text(os, maxLines = 1, softWrap = false) })
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text("Nenhuma sessão encontrada.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(filtered, key = { it.id }) { s ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenTimeline(s.id) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.userName?.takeIf { it.isNotBlank() } ?: "Anônimo (${s.id.take(8)})", fontWeight = FontWeight.SemiBold)
                            if (s.appVersion.isNotBlank() && s.appVersion != "Desconhecida") {
                                Text(if (s.appVersion.startsWith("v")) s.appVersion else "v${s.appVersion}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Text(
                            "${countryFlagEmoji(s.countryCode)} ${s.regionName} · ${s.deviceModel.ifBlank { s.osName }} (${s.osName} ${s.osVersion})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!s.clientIp.isNullOrBlank()) {
                            Text("IP: ${s.clientIp}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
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
private fun DashboardSubContent(state: TelemetryUiState) {
    var vodTab by remember { mutableStateOf("Principais Séries") }
    var sportsTab by remember { mutableStateOf("Campeonatos") }
    val vodRows = remember(state.topProps, vodTab) { SportsClassifier.filterVod(state.topProps, vodTab) }
    val sportsRows = remember(state.topProps, sportsTab) { SportsClassifier.filterSports(state.topProps, sportsTab) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.engagement?.let { eng ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard("Eventos / Visita", String.format("%.1f", if (eng.viewsPerVisit > 0) eng.viewsPerVisit else eng.avgEventsPerSession), modifier = Modifier.weight(1f))
                    KpiCard("Taxa de Rejeição", String.format("%.1f%%", eng.bounceRate), modifier = Modifier.weight(1f))
                }
            }
        }

        // Card de Mídia / VOD (Top Séries, Top Filmes, Top Canais)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Conteúdos Mais Assistidos", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Principais Séries", "Principais Filmes", "Principais Canais").forEach { tab ->
                            FilterChip(selected = vodTab == tab, onClick = { vodTab = tab }, label = { Text(tab, maxLines = 1, softWrap = false) })
                        }
                    }
                    if (vodRows.isEmpty()) {
                        Text("Nenhum conteúdo registrado para esta aba no período.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        vodRows.forEach { (label, count) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(count.toString(), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }
                    }
                }
            }
        }

        // Card de Esportes (Campeonatos, Partidas, Vôlei, Canais de Jogos)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Esportes e Transmissões", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Campeonatos", "Partidas", "Vôlei", "Canais de Jogos").forEach { tab ->
                            FilterChip(selected = sportsTab == tab, onClick = { sportsTab = tab }, label = { Text(tab, maxLines = 1, softWrap = false) })
                        }
                    }
                    if (sportsRows.isEmpty()) {
                        Text("Nenhum evento esportivo registrado para esta aba.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        sportsRows.forEach { (label, count) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(count.toString(), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            }
                        }
                    }
                }
            }
        }

        item { TopListCard("Fontes de Tráfego", state.trafficSources.map { it.name to it.value.toLong() }) }
        item { TopListCard("Principais Propriedades", state.topProps.map { "${it.stringKey}: ${it.stringValue}" to it.events }) }
        item { TopListCard("Principais Eventos", state.topEvents.map { it.name to it.value.toLong() }) }
        item { TopListCard("Sistemas Operacionais", state.topOs.map { it.name to it.value.toLong() }) }
        item { TopListCard("Versões do Aplicativo", state.topAppVersions.map { it.name to it.value.toLong() }) }
        item { TopListCard("Países", state.topCountries.map { "${countryFlagEmoji(it.name)} ${it.name}" to it.value.toLong() }) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonitorsSubContent(
    state: TelemetryUiState,
    onCreateMonitor: (String, String, Long) -> Unit,
    onDeleteMonitor: (Long) -> Unit,
    onOpenMonitorHistory: (Long) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var selectedMonitorId by remember { mutableStateOf<Long?>(null) }
    val okCount = state.monitors.count { it.lastStatus == "ok" }
    val failCount = state.monitors.count { it.lastStatus == "falha" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("RESUMO DOS MONITORES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                KpiCard("Ativos", okCount.toString(), accentColor = SuccessGreen, modifier = Modifier.weight(1f))
                KpiCard("Falhas", failCount.toString(), accentColor = DangerRed, modifier = Modifier.weight(1f))
                KpiCard("Total", state.monitors.size.toString(), modifier = Modifier.weight(1f))
            }
        }

        item {
            Button(onClick = { showCreate = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Criar Novo Monitor")
            }
        }

        if (state.databases.isNotEmpty()) {
            item {
                Text("SAÚDE DOS BANCOS DE DADOS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
            }
            items(state.databases, key = { "db_${it.name}" }) { db ->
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
                            Text("${db.name} (${db.engine})", fontWeight = FontWeight.SemiBold)
                            Text(db.endpoint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("${db.latencyMs}ms · ${db.status.uppercase()}", color = if (db.status == "ok") SuccessGreen else DangerRed, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        item {
            Text("MONITORES DE DISPONIBILIDADE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }

        if (state.monitors.isEmpty() && state.alerts.isEmpty()) {
            item {
                Text("Nenhum monitor ou alerta configurado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(state.monitors, key = { "m_${it.id}" }) { mon ->
                val isOk = mon.lastStatus == "ok"
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedMonitorId = mon.id
                        onOpenMonitorHistory(mon.id)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mon.name, fontWeight = FontWeight.SemiBold)
                            Text(mon.target, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Intervalo: ${mon.intervalSeconds}s · Status: ${mon.lastStatus.uppercase()}", style = MaterialTheme.typography.labelSmall, color = if (isOk) SuccessGreen else DangerRed)
                        }
                        IconButton(onClick = { onDeleteMonitor(mon.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = DangerRed)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var mName by remember { mutableStateOf("") }
        var mTarget by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Novo Monitor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = mName, onValueChange = { mName = it }, label = { Text("Nome do monitor") }, singleLine = true)
                    OutlinedTextField(value = mTarget, onValueChange = { mTarget = it }, label = { Text("Endereço (URL)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (mName.isNotBlank() && mTarget.isNotBlank()) {
                        onCreateMonitor(mName, mTarget, 300L)
                        showCreate = false
                    }
                }) { Text("Criar") }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancelar") }
            }
        )
    }

    if (selectedMonitorId != null) {
        ModalBottomSheet(onDismissRequest = { selectedMonitorId = null }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Histórico de Disponibilidade", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (state.selectedMonitorHistory.isEmpty()) {
                    Text("Sem registros de verificação.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.selectedMonitorHistory.take(25), key = { it.id }) { h ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatIsoDateBr(h.checkedAt), style = MaterialTheme.typography.labelSmall)
                                Text(h.status.uppercase(), color = if (h.status == "ok") SuccessGreen else DangerRed, fontWeight = FontWeight.Bold)
                            }
                        }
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
    onSaveAlerts: (String, AppAlertsConfig) -> Unit,
    onTestTelegram: (String) -> Unit,
    onTestWhatsgo: (String) -> Unit,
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

    var tgEnabled by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.telegramEnabled) }
    var tgToken by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.telegramBotToken) }
    var tgChat by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.telegramChatId) }
    var wgEnabled by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.whatsgoEnabled) }
    var wgUrl by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.whatsgoUrl) }
    var wgInstance by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.whatsgoInstance) }
    var wgToken by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.whatsgoToken) }
    var wgPhone by remember(app?.id, state.appAlertsConfig) { mutableStateOf(state.appAlertsConfig.whatsgoPhone) }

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
                        Text("Geral e Chave do Aplicativo", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
                        Text("Alertas e Notificações", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Telegram Ativo", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Switch(checked = tgEnabled, onCheckedChange = { tgEnabled = it })
                        }
                        OutlinedTextField(value = tgToken, onValueChange = { tgToken = it }, label = { Text("Token do Robô Telegram") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = tgChat, onValueChange = { tgChat = it }, label = { Text("Identificador do Chat") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("WhatsApp (WhatsGo) Ativo", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Switch(checked = wgEnabled, onCheckedChange = { wgEnabled = it })
                        }
                        OutlinedTextField(value = wgUrl, onValueChange = { wgUrl = it }, label = { Text("Endereço do WhatsGo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = wgInstance, onValueChange = { wgInstance = it }, label = { Text("Instância") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = wgToken, onValueChange = { wgToken = it }, label = { Text("Chave de Acesso") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = wgPhone, onValueChange = { wgPhone = it }, label = { Text("Número WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                        Button(
                            onClick = {
                                onSaveAlerts(
                                    app.id,
                                    AppAlertsConfig(
                                        telegramEnabled = tgEnabled,
                                        telegramBotToken = tgToken,
                                        telegramChatId = tgChat,
                                        whatsgoEnabled = wgEnabled,
                                        whatsgoUrl = wgUrl,
                                        whatsgoInstance = wgInstance,
                                        whatsgoToken = wgToken,
                                        whatsgoPhone = wgPhone,
                                        notifyOnError = true
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Salvar Configurações de Alertas")
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onTestTelegram(app.id) }, modifier = Modifier.weight(1f)) {
                                Text("Testar Telegram")
                            }
                            OutlinedButton(onClick = { onTestWhatsgo(app.id) }, modifier = Modifier.weight(1f)) {
                                Text("Testar WhatsApp")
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
                    Text("Atualizações e Sistema", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Servidor: ${state.baseUrl}", style = MaterialTheme.typography.bodySmall)
                    Text("Servidor Web: ${state.serverVersion}", style = MaterialTheme.typography.bodySmall)
                    Text("Aplicativo Nativo: v${BuildConfig.VERSION_NAME} (Código ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onCheckUpdates,
                        enabled = !state.checkingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (state.checkingUpdate) "Verificando..." else "Verificar Atualizações (Loja Oficial)")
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
                        Text("Excluir este aplicativo remove permanentemente o acesso e a chave do aplicativo.", style = MaterialTheme.typography.bodySmall)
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
