package com.ricardtech.telemetry.ui.components

import com.ricardtech.telemetry.data.model.PropItem

object SportsClassifier {
    private val channelKeys = setOf(
        "canal", "nome do canal", "📺 canal",
        "canal transmissão", "canal transmissao",
        "canal de jogo", "canal jogo", "canal do jogo"
    )

    private val voleiKeywords = listOf(
        "vôlei", "volei", "superliga", "vnl", "sada cruzeiro", "praia clube",
        "minas tênis", "minas tenis", "osasco", "sesi bauru", "joinville vôlei", "dentil"
    )

    private val sportsChannelKeywords = listOf(
        "premiere", "sportv", "espn", "cazétv", "cazetv", "combate", "bandsports",
        "band sports", "nosso futebol", "tnt sports", "fox sports", "canal goat",
        "conmebol", "dazn", "nba league", "ufc fight", "nfl network",
        "paramount+ esportes", "paramount esportes"
    )

    private val championshipPatterns = listOf(
        Regex("\\bbrasileir[aã]o\\b|\\bs[eé]rie\\s*[ab]\\b", RegexOption.IGNORE_CASE) to "Brasileirão",
        Regex("\\blibertadores\\b", RegexOption.IGNORE_CASE) to "Copa Libertadores",
        Regex("\\bsul-?americana\\b", RegexOption.IGNORE_CASE) to "Copa Sul-Americana",
        Regex("\\bcopa do brasil\\b", RegexOption.IGNORE_CASE) to "Copa do Brasil",
        Regex("\\bchampions(\\s+league)?\\b", RegexOption.IGNORE_CASE) to "UEFA Champions League",
        Regex("\\bpremier\\s+league\\b", RegexOption.IGNORE_CASE) to "Premier League",
        Regex("\\bla\\s+liga\\b", RegexOption.IGNORE_CASE) to "La Liga",
        Regex("\\bpaulist[aã]o\\b", RegexOption.IGNORE_CASE) to "Campeonato Paulista",
        Regex("\\bcarioca\\b", RegexOption.IGNORE_CASE) to "Campeonato Carioca",
        Regex("\\bsuperliga\\b", RegexOption.IGNORE_CASE) to "Superliga de Vôlei",
        Regex("\\bvnl\\b|liga das na[cç][oõ]es", RegexOption.IGNORE_CASE) to "VNL (Liga das Nações)",
        Regex("\\bnba\\b", RegexOption.IGNORE_CASE) to "NBA",
        Regex("\\bufc\\b", RegexOption.IGNORE_CASE) to "UFC",
        Regex("\\bf1\\b|f[oó]rmula\\s*1", RegexOption.IGNORE_CASE) to "Fórmula 1"
    )

    private val matchTimeRegex = Regex("\\b\\d{1,2}[:h]\\d{2}\\b.*(\\s+[x×]\\s+|\\s+vs\\.?\\s+)", RegexOption.IGNORE_CASE)
    private val matchTeamsRegex = Regex("^[A-Za-zÀ-ÿ0-9\\s.'-]{2,}\\s+(?:[x×]|vs\\.?)\\s+[A-Za-zÀ-ÿ0-9\\s.'-]{2,}(?:\\s*\\[\\d+\\])?$", RegexOption.IGNORE_CASE)
    private val episodePrefixRegex = Regex("^(s\\d+e\\d+|t\\d+e\\d+|ep\\d+|temp\\s*\\d+\\s*ep\\s*\\d+)\\s*[-:]*\\s*", RegexOption.IGNORE_CASE)
    private val episodeSuffixRegex = Regex("\\s*[-:]*\\s*(s\\d+\\s*e\\d+|t\\d+\\s*e\\d+|ep\\d+|temp\\s*\\d+|episódio\\s*\\d+).*$", RegexOption.IGNORE_CASE)

    fun isValidMediaTitle(value: String): Boolean {
        val t = value.trim()
        val low = t.lowercase()
        return t.isNotBlank() && t != "-" && t != "null" && t != "undefined" && !low.startsWith("xxx:") && !low.startsWith("xxx ")
    }

    fun isChannelPropertyKey(key: String) = channelKeys.contains(key.lowercase().trim())

    fun isMatchTitle(valStr: String): Boolean {
        val t = valStr.trim()
        if (!isValidMediaTitle(t)) return false
        return matchTimeRegex.containsMatchIn(t) || matchTeamsRegex.containsMatchIn(t)
    }

    fun isVoleiText(valStr: String): Boolean {
        val low = valStr.lowercase()
        return voleiKeywords.any { low.contains(it) }
    }

    fun isSportsChannel(valStr: String): Boolean {
        val low = valStr.lowercase().trim()
        if (!isValidMediaTitle(low)) return false
        return sportsChannelKeywords.any { low.contains(it) } ||
            (Regex("\\b(jogo|partida|futebol|v[oô]lei|ao vivo)\\b", RegexOption.IGNORE_CASE).containsMatchIn(low) && isMatchTitle(valStr))
    }

    fun extractChampionship(valStr: String): String? {
        for ((rx, label) in championshipPatterns) {
            if (rx.containsMatchIn(valStr)) return label
        }
        return null
    }

    fun filterVod(props: List<PropItem>, tab: String): List<Pair<String, Long>> {
        val grouped = linkedMapOf<String, Long>()
        val seriesKeys = setOf("título da série", "titulo da serie", "nome da série", "nome da serie", "série", "serie", "🍿 série")
        val movieKeys = setOf("título do filme", "titulo do filme", "nome do filme", "filme", "🎬 filme", "título", "titulo")
        val chanKeys = setOf("canal", "nome do canal", "📺 canal")

        for (r in props) {
            val k = r.stringKey.lowercase().trim()
            var v = r.stringValue.trim()
            if (!isValidMediaTitle(v)) continue
            val matched = when (tab) {
                "Principais Séries" -> if (seriesKeys.contains(k)) {
                    v = v.replace(episodePrefixRegex, "").replace(episodeSuffixRegex, "").trim()
                    true
                } else false
                "Principais Filmes" -> movieKeys.contains(k)
                else -> chanKeys.contains(k) && !isMatchTitle(v) && !isSportsChannel(v)
            }
            if (matched && v.isNotBlank()) {
                grouped[v] = (grouped[v] ?: 0L) + r.events
            }
        }
        return grouped.entries.sortedByDescending { it.value }.take(8).map { it.key to it.value }
    }

    fun filterSports(props: List<PropItem>, tab: String): List<Pair<String, Long>> {
        val grouped = linkedMapOf<String, Long>()
        for (r in props) {
            val k = r.stringKey.lowercase().trim()
            val v = r.stringValue.trim()
            if (!isValidMediaTitle(v)) continue
            val label: String? = when (tab) {
                "Campeonatos" -> when {
                    k in setOf("campeonato", "liga", "torneio") -> v
                    isChannelPropertyKey(k) -> extractChampionship(v)
                    else -> null
                }
                "Partidas" -> when {
                    k in setOf("partida", "jogo", "confronto") -> v
                    isChannelPropertyKey(k) && isMatchTitle(v) && !isVoleiText(v) -> v
                    else -> null
                }
                "Vôlei" -> {
                    val isVoleiKey = k in setOf("vôlei", "volei", "superliga", "vnl")
                    if (isVoleiKey || ((k in setOf("partida", "jogo", "campeonato") || isChannelPropertyKey(k)) && isVoleiText(v))) v else null
                }
                else -> {
                    val isSportsKey = k in setOf("canal transmissão", "canal transmissao", "canal de jogo", "canal jogo", "canal do jogo")
                    if (isSportsKey || (isChannelPropertyKey(k) && isSportsChannel(v))) v else null
                }
            }
            if (!label.isNullOrBlank()) {
                grouped[label] = (grouped[label] ?: 0L) + r.events
            }
        }
        return grouped.entries.sortedByDescending { it.value }.take(8).map { it.key to it.value }
    }
}
