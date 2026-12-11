package com.ricardtech.telemetry.ui.components

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

fun formatDuration(seconds: Long): String {
    if (seconds <= 0L) return "0s"
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        m > 0 -> "${m}m ${s}s"
        else -> "${s}s"
    }
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    }
}

fun formatIsoDateBr(iso: String): String {
    if (iso.isBlank()) return "—"
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val clean = iso.substringBefore('.').removeSuffix("Z")
        val date = parser.parse(clean) ?: return iso
        SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale("pt", "BR")).format(date)
    }.getOrDefault(iso)
}

fun countryFlagEmoji(code: String?): String {
    val clean = code?.trim()?.uppercase(Locale.US) ?: ""
    if (clean.length != 2 || !clean.all { it in 'A'..'Z' }) return "🌐"
    val first = Character.codePointAt(clean, 0) - 0x41 + 0x1F1E6
    val second = Character.codePointAt(clean, 1) - 0x41 + 0x1F1E6
    return String(Character.toChars(first)) + String(Character.toChars(second))
}

fun categoryLabel(category: String?): String {
    return when (category?.lowercase(Locale.US)) {
        "android" -> "Aplicativos Android"
        "web" -> "Web"
        "server" -> "Servidores & APIs"
        else -> "Outros"
    }
}
