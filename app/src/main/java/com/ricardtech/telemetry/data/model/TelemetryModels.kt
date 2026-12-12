package com.ricardtech.telemetry.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserAccount(
    val id: String = "",
    val name: String = "",
    val email: String = ""
)

data class VersionResponse(
    val version: String = "v3.1.5"
)

data class AppItem(
    val id: String = "",
    val name: String = "",
    val iconPath: String? = null,
    val appKey: String = "",
    val category: String? = null,
    val hasOwnership: Boolean = true,
    val hasEvents: Boolean = false,
    val lockReason: String? = null
)

data class CreateAppRequest(
    val name: String,
    val category: String
)

data class UpdateAppRequest(
    val name: String
)

data class KeyMetricsResponse(
    val current: KeyMetricsBucket = KeyMetricsBucket(),
    val previous: KeyMetricsBucket? = null
)

data class KeyMetricsBucket(
    val dailyUsers: Double = 0.0,
    val sessions: Long = 0L,
    val events: Long = 0L,
    val durationSeconds: Double = 0.0
)

data class PeriodicPoint(
    val period: String = "",
    val sessions: Long = 0L,
    val events: Long = 0L
)

data class BandwidthPoint(
    val bucketHour: String = "",
    val inboundBytes: Long = 0L,
    val outboundBytes: Long = 0L,
    val requestsCount: Long = 0L
)

data class TopNItem(
    val name: String = "",
    val value: Double = 0.0
)

data class AppShareDto(
    val email: String = "",
    val createdAt: String = ""
)

data class S3ExportConfig(
    val s3Endpoint: String = "",
    val s3Bucket: String = "",
    val s3Region: String = "us-east-1",
    val s3AccessKey: String = "",
    val s3SecretKey: String = "",
    val enabled: Boolean = true,
    val lastExportedAt: String? = null
)

data class MonitorItem(
    val id: Long = 0L,
    val name: String = "",
    val kind: String = "http",
    val target: String = "",
    val threshold: Double = 0.0,
    val intervalSeconds: Long = 300L,
    val enabled: Boolean = true,
    val lastStatus: String = "unknown",
    val lastCheckedAt: String? = null,
    val lastError: String? = null
)

data class CreateMonitorRequest(
    val name: String,
    val kind: String = "http",
    val target: String,
    val intervalSeconds: Long = 300L
)

data class MonitorHistoryItem(
    val id: Long = 0L,
    val checkedAt: String = "",
    val status: String = "",
    val detail: String? = null
)

data class DbHealthItem(
    val name: String = "",
    val engine: String = "",
    val endpoint: String = "",
    val status: String = "",
    val latencyMs: Long = 0L
)

data class AppAlertsConfig(
    val telegramEnabled: Boolean = false,
    val telegramBotToken: String = "",
    val telegramChatId: String = "",
    val whatsgoEnabled: Boolean = false,
    val whatsgoUrl: String = "",
    val whatsgoInstance: String = "",
    val whatsgoToken: String = "",
    val whatsgoPhone: String = "",
    val notifyOnError: Boolean = true
)

data class DeviceDetailedItem(
    val name: String = "",
    val devices: Long = 0L,
    val sessions: Long = 0L,
    val events: Long = 0L
)

data class EngagementStats(
    val avgSessionDuration: Double = 0.0,
    val avgEventsPerSession: Double = 0.0,
    val viewsPerVisit: Double = 0.0,
    val bounceRate: Double = 0.0
)

data class PropItem(
    val stringKey: String = "",
    val stringValue: String = "",
    val events: Long = 0L
)

data class SessionItem(
    val id: String = "",
    val startedAt: String = "",
    val duration: Long = 0L,
    val eventsCount: Long = 0L,
    val appVersion: String = "",
    val countryCode: String = "",
    val regionName: String = "",
    val osName: String = "",
    val osVersion: String = "",
    val deviceModel: String = "",
    val clientIp: String? = null,
    val dnsHost: String? = null,
    val userName: String? = null
)

data class PaginatedActivities(
    val items: List<SessionItem> = emptyList(),
    val total: Long = 0L,
    val page: Int = 1,
    val pageSize: Int = 25,
    val totalPages: Int = 1
)

data class SessionDetails(
    val id: String = "",
    val startedAt: String = "",
    val duration: Long = 0L,
    val eventsCount: Long = 0L,
    val appVersion: String = "",
    val countryCode: String = "",
    val regionName: String = "",
    val osName: String = "",
    val osVersion: String = "",
    val eventsName: List<String> = emptyList(),
    val eventsTimestamp: List<String> = emptyList(),
    val eventsStringProps: List<String> = emptyList()
)

data class ErrorItem(
    val errorId: String = "",
    val timestamp: String = "",
    val errorType: String = "",
    val errorMessage: String = "",
    val stackTrace: String? = null,
    val platform: String = "",
    val osName: String = "",
    val osVersion: String? = null,
    val appVersion: String = "",
    val sdkVersion: String? = null,
    val sessionId: String? = null,
    val severity: String = "error",
    val kind: String? = null
)

data class AlertRule(
    val id: String = "",
    val name: String = "",
    val metric: String = "",
    val threshold: Double = 0.0,
    val enabled: Boolean = true
)

data class AppUsageSummary(
    val id: String,
    val name: String,
    val category: String,
    val events: Long,
    val sessions: Long,
    val dailyUsers: Long,
    val liveCount: Int,
    val bandwidthBytes: Long
)
