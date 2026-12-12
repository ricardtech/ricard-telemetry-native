package com.ricardtech.telemetry.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ricardtech.telemetry.data.api.RetrofitClient
import com.ricardtech.telemetry.data.model.*
import com.ricardtech.telemetry.data.prefs.PrefsManager
import com.ricardtech.telemetry.data.updater.AppUpdateChecker
import com.ricardtech.telemetry.data.updater.AppUpdateInfo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class PeriodFilter(val label: String, val hours: Long, val granularity: String) {
    H24("24h", 24L, "Hour"),
    D7("7d", 24L * 7L, "Day"),
    D30("30d", 24L * 30L, "Day"),
    ALL("Tudo", 24L * 365L, "Day")
}

data class TelemetryUiState(
    val initialized: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val baseUrl: String = PrefsManager.DEFAULT_BASE_URL,
    val darkMode: Boolean = true,
    val serverVersion: String = "v3.1.5",
    val user: UserAccount? = null,
    val authError: String? = null,
    val apps: List<AppItem> = emptyList(),
    val selectedAppId: String = "",
    val period: PeriodFilter = PeriodFilter.H24,
    // Overview
    val totalBandwidthBytes: Long = 0L,
    val totalRequests: Long = 0L,
    val totalEvents: Long = 0L,
    val totalUsers: Long = 0L,
    val totalSessions: Long = 0L,
    val usageDurationSeconds: Double = 0.0,
    val bandwidthRows: List<BandwidthPoint> = emptyList(),
    val liveSessionsCount: Int = 0,
    val periodicSeries: List<PeriodicPoint> = emptyList(),
    val appSummaries: List<AppUsageSummary> = emptyList(),
    // Activity & Timeline
    val activities: PaginatedActivities? = null,
    val activityPage: Int = 1,
    val activityAppIdUsed: String = "",
    val selectedTimeline: SessionDetails? = null,
    val timelineLoading: Boolean = false,
    // Errors
    val errors: List<ErrorItem> = emptyList(),
    val selectedError: ErrorItem? = null,
    val errorDetailLoading: Boolean = false,
    // Analytics / Live / Sessions / Alerts
    val topCountries: List<TopNItem> = emptyList(),
    val topRegions: List<TopNItem> = emptyList(),
    val topOs: List<TopNItem> = emptyList(),
    val topAppVersions: List<TopNItem> = emptyList(),
    val topEvents: List<TopNItem> = emptyList(),
    val topDevices: List<DeviceDetailedItem> = emptyList(),
    val trafficSources: List<TopNItem> = emptyList(),
    val topProps: List<PropItem> = emptyList(),
    val engagement: EngagementStats? = null,
    val liveSessions: List<SessionItem> = emptyList(),
    val historicalSessions: PaginatedActivities? = null,
    val alerts: List<AlertRule> = emptyList(),
    val appAlertsConfig: AppAlertsConfig = AppAlertsConfig(),
    val shares: List<AppShareDto> = emptyList(),
    val s3Config: S3ExportConfig = S3ExportConfig(),
    val monitors: List<MonitorItem> = emptyList(),
    val databases: List<DbHealthItem> = emptyList(),
    val selectedMonitorHistory: List<MonitorHistoryItem> = emptyList(),
    val availableUpdate: AppUpdateInfo? = null,
    val checkingUpdate: Boolean = false,
    val statusMessage: String? = null
) {
    val selectedApp: AppItem?
        get() = apps.find { it.id == selectedAppId }
}

class TelemetryViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PrefsManager(application)
    private val client = RetrofitClient(application)

    private val _state = MutableStateFlow(TelemetryUiState())
    val state: StateFlow<TelemetryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val savedUrl = prefs.baseUrl.first()
            val savedApp = prefs.selectedAppId.first()
            val dark = prefs.darkMode.first()
            _state.update { it.copy(baseUrl = savedUrl, selectedAppId = savedApp, darkMode = dark) }
            restoreSession()
        }
    }

    private fun api() = client.api(_state.value.baseUrl)

    private fun isoRange(period: PeriodFilter): Pair<String, String> {
        val now = Date()
        val from = Date(now.time - period.hours * 3600_000L)
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return fmt.format(from) to fmt.format(now)
    }

    fun toggleDarkMode() {
        val next = !_state.value.darkMode
        _state.update { it.copy(darkMode = next) }
        viewModelScope.launch { prefs.setDarkMode(next) }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun restoreSession() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, authError = null) }
            try {
                val me = api().getMe()
                val apps = api().listApps()
                val ver = runCatching { api().getVersion().version }.getOrDefault("v3.1.5")
                val validSelected = _state.value.selectedAppId.takeIf { id -> apps.any { it.id == id } } ?: ""
                _state.update {
                    it.copy(
                        initialized = true,
                        isLoading = false,
                        user = me,
                        apps = apps,
                        selectedAppId = validSelected,
                        serverVersion = ver
                    )
                }
                refreshAll()
            } catch (_: Exception) {
                _state.update { it.copy(initialized = true, isLoading = false, user = null) }
            }
        }
    }

    fun login(email: String, password: String, serverUrl: String) {
        viewModelScope.launch {
            val cleanUrl = serverUrl.trim().let { if (it.endsWith("/")) it else "$it/" }
            prefs.setBaseUrl(cleanUrl)
            _state.update { it.copy(isLoading = true, authError = null, baseUrl = cleanUrl) }
            try {
                val resp = client.api(cleanUrl).login(LoginRequest(email.trim(), password))
                if (!resp.isSuccessful) {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            authError = "Credenciais inválidas (HTTP ${resp.code()})."
                        )
                    }
                    return@launch
                }
                val me = api().getMe()
                val apps = api().listApps()
                val ver = runCatching { api().getVersion().version }.getOrDefault("v3.1.5")
                _state.update {
                    it.copy(
                        isLoading = false,
                        user = me,
                        apps = apps,
                        serverVersion = ver,
                        authError = null
                    )
                }
                refreshAll()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        authError = e.localizedMessage ?: "Erro ao conectar ao servidor."
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { api().signout() }
            client.cookieJar.clear()
            prefs.setSelectedAppId("")
            _state.update {
                TelemetryUiState(
                    initialized = true,
                    baseUrl = it.baseUrl,
                    darkMode = it.darkMode
                )
            }
        }
    }

    fun selectApp(appId: String) {
        _state.update { it.copy(selectedAppId = appId, activityPage = 1) }
        viewModelScope.launch { prefs.setSelectedAppId(appId) }
        refreshAll()
    }

    fun setPeriod(period: PeriodFilter) {
        _state.update { it.copy(period = period) }
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }
            try {
                loadOverviewInternal()
                loadActivityInternal(_state.value.activityPage)
                loadErrorsInternal()
                loadAnalyticsInternal()
            } finally {
                _state.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private suspend fun loadOverviewInternal() {
        val apps = _state.value.apps
        if (apps.isEmpty()) return
        val selectedId = _state.value.selectedAppId
        val targetApps = if (selectedId.isNotBlank()) apps.filter { it.id == selectedId } else apps
        val (from, to) = isoRange(_state.value.period)
        val gran = _state.value.period.granularity

        val summaries = coroutineScope {
            targetApps.map { app ->
                async {
                    val metrics = runCatching { api().getMetrics(app.id, from, to, gran) }.getOrNull()?.current ?: KeyMetricsBucket()
                    val periodic = runCatching { api().getPeriodic(app.id, from, to, gran) }.getOrDefault(emptyList())
                    val live = runCatching { api().getLiveSessions(app.id) }.getOrDefault(emptyList())
                    val bw = runCatching { api().getBandwidth(app.id) }.getOrDefault(emptyList())
                    val bwBytes = bw.sumOf { it.inboundBytes + it.outboundBytes }
                    val bwReqs = bw.sumOf { it.requestsCount }
                    Triple(
                        AppUsageSummary(
                            id = app.id,
                            name = app.name,
                            category = app.category ?: "other",
                            events = metrics.events,
                            sessions = metrics.sessions,
                            dailyUsers = metrics.dailyUsers.toLong(),
                            liveCount = live.size,
                            bandwidthBytes = bwBytes
                        ),
                        periodic,
                        Pair(bwReqs, metrics.durationSeconds)
                    )
                }
            }.awaitAll()
        }

        val seriesMap = linkedMapOf<String, Pair<Long, Long>>()
        for ((_, pts, _) in summaries) {
            for (pt in pts) {
                val cur = seriesMap[pt.period] ?: (0L to 0L)
                seriesMap[pt.period] = (cur.first + pt.sessions) to (cur.second + pt.events)
            }
        }
        val mergedSeries = seriesMap.entries
            .sortedBy { it.key }
            .map { PeriodicPoint(it.key, it.value.first, it.value.second) }

        val sortedSummaries = summaries.map { it.first }.sortedByDescending { it.events }
        val durations = summaries.map { it.third.second }.filter { it > 0.0 }
        val avgDuration = if (durations.isEmpty()) 0.0 else durations.average()
        val sumRequests: Long = summaries.sumOf { it.third.first }

        _state.update {
            it.copy(
                totalEvents = sortedSummaries.sumOf { s -> s.events },
                totalUsers = sortedSummaries.sumOf { s -> s.dailyUsers },
                totalSessions = sortedSummaries.sumOf { s -> s.sessions },
                usageDurationSeconds = avgDuration,
                liveSessionsCount = sortedSummaries.sumOf { s -> s.liveCount },
                totalBandwidthBytes = sortedSummaries.sumOf { s -> s.bandwidthBytes },
                totalRequests = sumRequests,
                periodicSeries = mergedSeries,
                appSummaries = sortedSummaries
            )
        }
    }

    fun loadActivityPage(page: Int) {
        viewModelScope.launch {
            loadActivityInternal(page)
        }
    }

    private suspend fun loadActivityInternal(page: Int) {
        val targetAppId = _state.value.selectedAppId.ifBlank {
            _state.value.appSummaries.firstOrNull()?.id ?: _state.value.apps.firstOrNull()?.id ?: return
        }
        val res = runCatching { api().getActivitySessions(targetAppId, page, 25) }.getOrNull()
        _state.update {
            it.copy(
                activities = res,
                activityPage = page,
                activityAppIdUsed = targetAppId
            )
        }
    }

    fun openSessionTimeline(sessionId: String) {
        val targetAppId = _state.value.selectedAppId.ifBlank { _state.value.activityAppIdUsed }
        if (targetAppId.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(timelineLoading = true, selectedTimeline = SessionDetails(id = sessionId)) }
            val details = runCatching { api().getSessionDetails(targetAppId, sessionId) }.getOrNull()
            _state.update { it.copy(timelineLoading = false, selectedTimeline = details) }
        }
    }

    fun closeSessionTimeline() {
        _state.update { it.copy(selectedTimeline = null) }
    }

    private suspend fun loadErrorsInternal() {
        val selectedId = _state.value.selectedAppId
        val targetAppId = selectedId.ifBlank {
            _state.value.appSummaries.firstOrNull()?.id ?: _state.value.apps.firstOrNull()?.id ?: return
        }
        val list = runCatching { api().getAppErrors(targetAppId) }.getOrDefault(emptyList())
        _state.update { it.copy(errors = list) }
    }

    fun openErrorDetail(err: ErrorItem) {
        _state.update { it.copy(selectedError = err, errorDetailLoading = true) }
        val targetAppId = _state.value.selectedAppId.ifBlank {
            _state.value.appSummaries.firstOrNull()?.id ?: _state.value.apps.firstOrNull()?.id ?: return
        }
        viewModelScope.launch {
            val full = runCatching { api().getAppErrorById(targetAppId, err.errorId) }.getOrNull()
            _state.update {
                it.copy(
                    errorDetailLoading = false,
                    selectedError = full?.takeIf { f -> f.errorId.isNotBlank() } ?: err
                )
            }
        }
    }

    fun closeErrorDetail() {
        _state.update { it.copy(selectedError = null) }
    }

    private suspend fun loadAnalyticsInternal() {
        val targetAppId = _state.value.selectedAppId.ifBlank {
            _state.value.appSummaries.firstOrNull()?.id ?: _state.value.apps.firstOrNull()?.id ?: return
        }
        val (from, to) = isoRange(_state.value.period)
        coroutineScope {
            val countriesD = async { runCatching { api().getTopCountries(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val regionsD = async { runCatching { api().getTopRegions(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val osD = async { runCatching { api().getTopOs(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val versD = async { runCatching { api().getTopAppVersions(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val eventsD = async { runCatching { api().getTopEvents(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val devicesD = async { runCatching { api().getTopDevicesDetailed(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val sourcesD = async { runCatching { api().getTrafficSources(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val propsD = async { runCatching { api().getTopProps(targetAppId, from, to) }.getOrDefault(emptyList()) }
            val engD = async { runCatching { api().getEngagement(targetAppId, from, to) }.getOrNull() }
            val liveD = async { runCatching { api().getLiveSessions(targetAppId) }.getOrDefault(emptyList()) }
            val alertsD = async { runCatching { api().getAlerts(targetAppId) }.getOrDefault(emptyList()) }
            val alertsCfgD = async { runCatching { api().getAppAlertsConfig(targetAppId) }.getOrNull() }
            val sharesD = async { runCatching { api().listShares(targetAppId) }.getOrDefault(emptyList()) }
            val s3D = async { runCatching { api().getS3Export(targetAppId) }.getOrNull() }
            val monD = async { runCatching { api().listMonitors() }.getOrDefault(emptyList()) }
            val dbsD = async { runCatching { api().getDatabasesHealth() }.getOrDefault(emptyList()) }
            val bwD = async { runCatching { api().getBandwidth(targetAppId) }.getOrDefault(emptyList()) }

            _state.update {
                it.copy(
                    topCountries = countriesD.await(),
                    topRegions = regionsD.await(),
                    topOs = osD.await(),
                    topAppVersions = versD.await(),
                    topEvents = eventsD.await(),
                    topDevices = devicesD.await(),
                    trafficSources = sourcesD.await(),
                    topProps = propsD.await(),
                    engagement = engD.await(),
                    liveSessions = liveD.await(),
                    alerts = alertsD.await(),
                    appAlertsConfig = alertsCfgD.await() ?: AppAlertsConfig(),
                    shares = sharesD.await(),
                    s3Config = s3D.await() ?: S3ExportConfig(),
                    monitors = monD.await(),
                    databases = dbsD.await(),
                    bandwidthRows = bwD.await()
                )
            }
        }
    }

    fun createApp(name: String, category: String) {
        viewModelScope.launch {
            runCatching {
                val created = api().createApp(CreateAppRequest(name.trim(), category))
                val apps = api().listApps()
                _state.update {
                    it.copy(
                        apps = apps,
                        selectedAppId = created.id,
                        statusMessage = "Aplicativo '${created.name}' criado."
                    )
                }
                prefs.setSelectedAppId(created.id)
                refreshAll()
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao criar aplicativo: ${e.message}") }
            }
        }
    }

    fun renameApp(appId: String, newName: String) {
        viewModelScope.launch {
            runCatching {
                api().updateApp(appId, UpdateAppRequest(newName.trim()))
                val apps = api().listApps()
                _state.update { it.copy(apps = apps, statusMessage = "Nome atualizado para '${newName.trim()}'.") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao atualizar: ${e.message}") }
            }
        }
    }

    fun deleteApp(appId: String) {
        viewModelScope.launch {
            runCatching {
                api().deleteApp(appId)
                val apps = api().listApps()
                prefs.setSelectedAppId("")
                _state.update {
                    it.copy(
                        apps = apps,
                        selectedAppId = "",
                        statusMessage = "Aplicativo removido com sucesso."
                    )
                }
                refreshAll()
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao excluir aplicativo: ${e.message}") }
            }
        }
    }

    fun addShare(appId: String, email: String) {
        viewModelScope.launch {
            runCatching {
                api().addShare(appId, email.trim())
                val shares = api().listShares(appId)
                _state.update { it.copy(shares = shares, statusMessage = "Acesso compartilhado com ${email.trim()}.") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao compartilhar: ${e.message}") }
            }
        }
    }

    fun removeShare(appId: String, email: String) {
        viewModelScope.launch {
            runCatching {
                api().removeShare(appId, email)
                val shares = api().listShares(appId)
                _state.update { it.copy(shares = shares, statusMessage = "Compartilhamento removido.") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao remover: ${e.message}") }
            }
        }
    }

    fun saveS3Export(appId: String, config: S3ExportConfig) {
        viewModelScope.launch {
            runCatching {
                api().saveS3Export(appId, config)
                _state.update { it.copy(s3Config = config, statusMessage = "Configuração S3/RustFS salva!") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao salvar S3: ${e.message}") }
            }
        }
    }

    fun syncS3Export(appId: String) {
        viewModelScope.launch {
            runCatching {
                api().syncS3Export(appId)
                _state.update { it.copy(statusMessage = "Sincronização RustFS/S3 iniciada!") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao sincronizar S3: ${e.message}") }
            }
        }
    }

    fun checkForUpdates(manual: Boolean = false) {
        viewModelScope.launch {
            _state.update { it.copy(checkingUpdate = true) }
            val res = AppUpdateChecker.checkForUpdates(getApplication())
            res.onSuccess { info ->
                if (info.hasUpdate) {
                    _state.update { it.copy(checkingUpdate = false, availableUpdate = info) }
                } else {
                    _state.update {
                        it.copy(
                            checkingUpdate = false,
                            statusMessage = if (manual) "Você já está na versão mais recente." else null
                        )
                    }
                }
            }.onFailure { e ->
                _state.update {
                    it.copy(
                        checkingUpdate = false,
                        statusMessage = if (manual) "Não foi possível verificar atualizações: ${e.message}" else null
                    )
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        _state.update { it.copy(availableUpdate = null) }
    }

    fun createMonitor(name: String, target: String, intervalSeconds: Long) {
        viewModelScope.launch {
            runCatching {
                api().createMonitor(CreateMonitorRequest(name.trim(), "http", target.trim(), intervalSeconds))
                val list = api().listMonitors()
                _state.update { it.copy(monitors = list, statusMessage = "Monitor '${name.trim()}' criado.") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao criar monitor: ${e.message}") }
            }
        }
    }

    fun deleteMonitor(id: Long) {
        viewModelScope.launch {
            runCatching {
                api().deleteMonitor(id)
                val list = api().listMonitors()
                _state.update { it.copy(monitors = list, statusMessage = "Monitor excluído.") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao excluir monitor: ${e.message}") }
            }
        }
    }

    fun loadMonitorHistory(id: Long) {
        viewModelScope.launch {
            val hist = runCatching { api().getMonitorHistory(id) }.getOrDefault(emptyList())
            _state.update { it.copy(selectedMonitorHistory = hist) }
        }
    }

    fun testTelegramAlert(appId: String) {
        viewModelScope.launch {
            runCatching {
                api().testTelegramAlert(appId)
                _state.update { it.copy(statusMessage = "Alerta de teste enviado pelo Telegram!") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Falha no teste Telegram: ${e.message}") }
            }
        }
    }

    fun testWhatsgoAlert(appId: String) {
        viewModelScope.launch {
            runCatching {
                api().testWhatsgoAlert(appId)
                _state.update { it.copy(statusMessage = "Alerta de teste enviado pelo WhatsApp!") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Falha no teste WhatsApp: ${e.message}") }
            }
        }
    }

    fun saveAppAlertsConfig(appId: String, config: AppAlertsConfig) {
        viewModelScope.launch {
            runCatching {
                api().saveAppAlertsConfig(appId, config)
                _state.update { it.copy(appAlertsConfig = config, statusMessage = "Alertas do aplicativo salvos!") }
            }.onFailure { e ->
                _state.update { it.copy(statusMessage = "Erro ao salvar alertas: ${e.message}") }
            }
        }
    }
}
