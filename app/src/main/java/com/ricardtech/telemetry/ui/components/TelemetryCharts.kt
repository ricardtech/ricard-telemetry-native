package com.ricardtech.telemetry.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.ricardtech.telemetry.data.model.AppItem
import com.ricardtech.telemetry.data.model.PeriodicPoint
import com.ricardtech.telemetry.ui.theme.PrimaryBlue

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String? = null,
    accentColor: Color = PrimaryBlue,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ActivityLineChart(
    points: List<PeriodicPoint>,
    showEvents: Boolean,
    is24h: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lineColor = if (showEvents) PrimaryBlue else Color(0xFF10B981)
    val values = points.map { if (showEvents) it.events.toFloat() else it.sessions.toFloat() }
    val maxVal = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    var selectedIdx by remember(points, showEvents) { mutableStateOf<Int?>(null) }

    if (points.isEmpty() || values.all { it == 0f }) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nenhum evento registrado no período.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        selectedIdx?.let { idx ->
            val pt = points.getOrNull(idx)
            if (pt != null) {
                val valNum = if (showEvents) pt.events else pt.sessions
                val labelType = if (showEvents) "eventos" else "sessões"
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = lineColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, lineColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${formatChartTimeBr(pt.period, is24h)} — $valNum $labelType",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = lineColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.height(160.dp).padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${maxVal.toLong()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${(maxVal / 2f).toLong()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp)
                    .padding(vertical = 8.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (values.size > 1) {
                                val stepX = size.width.toFloat() / (values.size - 1)
                                val idx = (offset.x / stepX).roundToInt().coerceIn(0, values.lastIndex)
                                selectedIdx = idx
                            } else if (values.size == 1) {
                                selectedIdx = 0
                            }
                        }
                    }
            ) {
                val w = size.width
                val h = size.height
                val stepX = if (values.size > 1) w / (values.size - 1) else w

                for (i in 0..2) {
                    val y = h * (i / 2f)
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
                }

                val linePath = Path()
                val fillPath = Path()
                val coords = mutableListOf<Offset>()
                values.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = h - (v / maxVal) * (h - 12f) - 6f
                    coords.add(Offset(x, y))
                    if (idx == 0) {
                        linePath.moveTo(x, y)
                        fillPath.moveTo(x, h)
                        fillPath.lineTo(x, y)
                    } else {
                        linePath.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (idx == values.lastIndex) {
                        fillPath.lineTo(x, h)
                        fillPath.close()
                    }
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                coords.forEachIndexed { idx, pt ->
                    val isSel = selectedIdx == idx
                    drawCircle(
                        color = if (isSel) Color.White else lineColor,
                        radius = if (isSel) 5.dp.toPx() else 3.dp.toPx(),
                        center = pt
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatChartTimeBr(points.first().period, is24h),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Toque no gráfico para detalhes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatChartTimeBr(points.last().period, is24h),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSelectorBottomSheet(
    apps: List<AppItem>,
    selectedAppId: String,
    allowAllApps: Boolean = true,
    title: String = "Selecionar aplicativo",
    onSelectApp: (String) -> Unit,
    onCreateApp: ((name: String, category: String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (allowAllApps) {
                    item {
                        AppSelectorRow(
                            name = "Todos os Aplicativos",
                            subtitle = "Visão consolidada",
                            selected = selectedAppId.isBlank(),
                            isGlobal = true,
                            onClick = {
                                onSelectApp("")
                                onDismiss()
                            }
                        )
                    }
                }

                val categoryOrder = listOf("android", "web", "server", "other")
                val grouped = apps.groupBy { resolveAppCategory(it) }
                categoryOrder.forEach { cat ->
                    val groupApps = grouped[cat].orEmpty()
                    if (groupApps.isNotEmpty()) {
                        item {
                            Text(
                                text = categoryLabel(cat).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp, bottom = 2.dp)
                            )
                        }
                        items(groupApps, key = { it.id }) { app ->
                            AppSelectorRow(
                                name = app.name,
                                subtitle = app.appKey.take(16),
                                selected = selectedAppId == app.id,
                                isGlobal = false,
                                onClick = {
                                    onSelectApp(app.id)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }

            if (onCreateApp != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                TextButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Adicionar novo aplicativo")
                }
            }
        }
    }

    if (showCreateDialog && onCreateApp != null) {
        var newName by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("android") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Novo aplicativo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nome do aplicativo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("android" to "Android", "web" to "Web", "server" to "Servidor").forEach { (id, lbl) ->
                            FilterChip(
                                selected = category == id,
                                onClick = { category = id },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.trim().length >= 2) {
                            onCreateApp(newName.trim(), category)
                            showCreateDialog = false
                            onDismiss()
                        }
                    }
                ) { Text("Criar") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AppSelectorRow(
    name: String,
    subtitle: String,
    selected: Boolean,
    isGlobal: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isGlobal) {
                    Icon(Icons.Default.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                } else {
                    Text(
                        text = name.take(1).uppercase(),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
