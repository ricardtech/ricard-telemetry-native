package com.ricardtech.telemetry.ui.components

import org.json.JSONObject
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

fun formatChartTimeBr(period: String, is24h: Boolean): String {
    if (period.isBlank()) return ""
    return runCatching {
        val clean = period.trim().replace(" ", "T").substringBefore('.').removeSuffix("Z")
        val pattern = if (clean.length <= 10) "yyyy-MM-dd" else "yyyy-MM-dd'T'HH:mm:ss"
        val parser = SimpleDateFormat(pattern, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(clean) ?: return period
        val outFmt = if (is24h && clean.length > 10) "HH:mm" else "dd/MM"
        SimpleDateFormat(outFmt, Locale("pt", "BR")).format(date)
    }.getOrDefault(period.takeLast(5))
}

private val propKeyTranslations = mapOf(
    "install_id" to "ID de Instalação",
    "device_id" to "Código do Dispositivo",
    "device_model" to "Modelo",
    "device_type" to "Tipo de Aparelho",
    "app_version" to "Versão do App",
    "os_version" to "Versão do Sistema",
    "package_name" to "Pacote",
    "client_ip" to "IP do Cliente",
    "dns_host" to "Servidor DNS",
    "connection_type" to "Conexão",
    "user_name" to "Usuário"
)

fun parseTimelineProps(rawJson: String): List<Pair<String, String>> {
    val trimmed = rawJson.trim()
    if (trimmed.isBlank() || trimmed == "{}") return emptyList()
    return runCatching {
        val obj = JSONObject(trimmed)
        val out = mutableListOf<Pair<String, String>>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val v = obj.optString(k, "").trim()
            if (v.isBlank() || v == "null") continue
            val translated = propKeyTranslations[k.lowercase()] ?: k
            out.add(translated to v)
        }
        out
    }.getOrDefault(emptyList())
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
        "server" -> "Servidores e APIs"
        else -> "Outros"
    }
}
