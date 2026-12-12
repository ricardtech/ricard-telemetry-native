package com.ricardtech.telemetry.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ricardtech.telemetry.ui.components.ActivityLineChart
import com.ricardtech.telemetry.ui.components.KpiCard
import com.ricardtech.telemetry.ui.components.formatBytes
import com.ricardtech.telemetry.ui.theme.PrimaryBlue
import com.ricardtech.telemetry.ui.theme.SuccessGreen
import com.ricardtech.telemetry.viewmodel.PeriodFilter
import com.ricardtech.telemetry.viewmodel.TelemetryUiState

@Composable
fun OverviewScreen(
    state: TelemetryUiState,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onRefresh: () -> Unit,
    onOpenAppAnalytics: (String) -> Unit
) {
    var showEventsChart by remember { mutableStateOf(true) }
    var geoTab by remember { mutableStateOf("countries") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.selectedAppId.isBlank()) "Visão Geral Unificada" else (state.selectedApp?.name ?: "Aplicativo"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.selectedAppId.isBlank()) "Consolidação de ${state.apps.size} aplicativos" else "Métricas do aplicativo selecionado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(PeriodFilter.H24, PeriodFilter.D7, PeriodFilter.D30).forEach { p ->
                    FilterChip(
                        selected = state.period == p,
                        onClick = { onSelectPeriod(p) },
                        label = { Text(p.label) }
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Banda Total (API)",
                        value = formatBytes(state.totalBandwidthBytes),
                        subtitle = "${state.totalRequests} requisições",
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Eventos",
                        value = state.totalEvents.toString(),
                        subtitle = "Período ${state.period.label}",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    KpiCard(
                        title = "Usuários Diários",
                        value = state.totalUsers.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "Sessões",
                        value = state.totalSessions.toString(),
                        subtitle = "${state.liveSessionsCount} ao vivo agora",
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showEventsChart) "Eventos no período" else "Sessões no período",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = showEventsChart,
                                onClick = { showEventsChart = true },
                                label = { Text("Eventos", maxLines = 1, softWrap = false) }
                            )
                            FilterChip(
                                selected = !showEventsChart,
                                onClick = { showEventsChart = false },
                                label = { Text("Sessões", maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    ActivityLineChart(
                        points = state.periodicSeries,
                        showEvents = showEventsChart,
                        is24h = state.period == PeriodFilter.H24
                    )
                }
            }
        }

        item {
            Text(
                text = "Consumo por aplicativo (toque para analisar)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        val activeApps = state.appSummaries.filter { it.events > 0 || state.selectedAppId.isNotBlank() }
        val maxEvents = (activeApps.maxOfOrNull { it.events } ?: 1L).coerceAtLeast(1L)

        if (activeApps.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "Nenhum evento registrado no período selecionado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(activeApps, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenAppAnalytics(item.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.sessions} sessões · ${item.liveCount} ao vivo",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${item.events}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (item.events.toFloat() / maxEvents.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = PrimaryBlue,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        if (state.topCountries.isNotEmpty() || state.topRegions.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (geoTab == "countries") "Principais Países" else "Principais Regiões",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = geoTab == "countries",
                            onClick = { geoTab = "countries" },
                            label = { Text("Países", maxLines = 1, softWrap = false) }
                        )
                        FilterChip(
                            selected = geoTab == "regions",
                            onClick = { geoTab = "regions" },
                            label = { Text("Regiões", maxLines = 1, softWrap = false) }
                        )
                    }
                }
            }
            item {
                val geoRows = if (geoTab == "countries") state.topCountries else state.topRegions
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (geoRows.isEmpty()) {
                            Text("Sem dados no período.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            geoRows.take(6).forEach { c ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    val label = if (geoTab == "countries") {
                                        "${com.ricardtech.telemetry.ui.components.countryFlagEmoji(c.name)} ${c.name}"
                                    } else c.name
                                    Text(label, style = MaterialTheme.typography.bodySmall)
                                    Text("${c.value.toLong()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
