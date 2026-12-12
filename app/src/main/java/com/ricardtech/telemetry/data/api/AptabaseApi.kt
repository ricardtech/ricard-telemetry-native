package com.ricardtech.telemetry.data.api

import com.ricardtech.telemetry.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface AptabaseApi {
    @GET("api/version")
    suspend fun getVersion(): VersionResponse

    @POST("api/_auth/login")
    suspend fun login(@Body body: LoginRequest): Response<Unit>

    @GET("api/_auth/me")
    suspend fun getMe(): UserAccount

    @POST("api/_auth/signout")
    suspend fun signout(): Response<Unit>

    @GET("api/_apps")
    suspend fun listApps(): List<AppItem>

    @POST("api/_apps")
    suspend fun createApp(@Body body: CreateAppRequest): AppItem

    @PUT("api/_apps/{appId}")
    suspend fun updateApp(@Path("appId") appId: String, @Body body: UpdateAppRequest): AppItem

    @DELETE("api/_apps/{appId}")
    suspend fun deleteApp(@Path("appId") appId: String): Response<Unit>

    @GET("api/_stats/metrics")
    suspend fun getMetrics(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String,
        @Query("granularity") granularity: String = "Hour"
    ): KeyMetricsResponse

    @GET("api/_stats/periodic")
    suspend fun getPeriodic(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String,
        @Query("granularity") granularity: String = "Hour"
    ): List<PeriodicPoint>

    @GET("api/_stats/bandwidth")
    suspend fun getBandwidth(@Query("appId") appId: String): List<BandwidthPoint>

    @GET("api/_stats/live-sessions")
    suspend fun getLiveSessions(@Query("appId") appId: String): List<SessionItem>

    @GET("api/_stats/activity-sessions")
    suspend fun getActivitySessions(
        @Query("appId") appId: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 25
    ): PaginatedActivities

    @GET("api/_stats/historical-sessions")
    suspend fun getHistoricalSessions(
        @Query("appId") appId: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 25
    ): PaginatedActivities

    @GET("api/_stats/live-session-details")
    suspend fun getSessionDetails(
        @Query("appId") appId: String,
        @Query("sessionId") sessionId: String
    ): SessionDetails

    @GET("api/_stats/top-countries")
    suspend fun getTopCountries(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-regions")
    suspend fun getTopRegions(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-operatingsystems")
    suspend fun getTopOs(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-appversions")
    suspend fun getTopAppVersions(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-events")
    suspend fun getTopEvents(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-devices-detailed")
    suspend fun getTopDevicesDetailed(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<DeviceDetailedItem>

    @GET("api/_stats/engagement")
    suspend fun getEngagement(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): EngagementStats

    @GET("api/_stats/traffic-sources")
    suspend fun getTrafficSources(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<TopNItem>

    @GET("api/_stats/top-props")
    suspend fun getTopProps(
        @Query("appId") appId: String,
        @Query("dateFrom") dateFrom: String,
        @Query("dateTo") dateTo: String
    ): List<PropItem>

    @GET("api/v0/apps/{appId}/errors")
    suspend fun getAppErrors(@Path("appId") appId: String): List<ErrorItem>

    @GET("api/v0/apps/{appId}/errors/{errorId}")
    suspend fun getAppErrorById(
        @Path("appId") appId: String,
        @Path("errorId") errorId: String
    ): ErrorItem

    @GET("api/apps/{appId}/alerts")
    suspend fun getAlerts(@Path("appId") appId: String): List<AlertRule>

    @GET("api/_apps/{appId}/shares")
    suspend fun listShares(@Path("appId") appId: String): List<AppShareDto>

    @PUT("api/_apps/{appId}/shares/{email}")
    suspend fun addShare(@Path("appId") appId: String, @Path("email") email: String): Response<Unit>

    @DELETE("api/_apps/{appId}/shares/{email}")
    suspend fun removeShare(@Path("appId") appId: String, @Path("email") email: String): Response<Unit>

    @GET("api/apps/{appId}/export/s3")
    suspend fun getS3Export(@Path("appId") appId: String): S3ExportConfig

    @PUT("api/apps/{appId}/export/s3")
    suspend fun saveS3Export(@Path("appId") appId: String, @Body body: S3ExportConfig): Response<Unit>

    @POST("api/apps/{appId}/export/s3/sync")
    suspend fun syncS3Export(@Path("appId") appId: String): Response<Unit>

    @GET("api/monitors")
    suspend fun listMonitors(): List<MonitorItem>

    @POST("api/monitors")
    suspend fun createMonitor(@Body body: CreateMonitorRequest): MonitorItem

    @DELETE("api/monitors/{id}")
    suspend fun deleteMonitor(@Path("id") id: Long): Response<Unit>

    @GET("api/monitors/{id}/history")
    suspend fun getMonitorHistory(@Path("id") id: Long): List<MonitorHistoryItem>

    @GET("api/monitors/databases")
    suspend fun getDatabasesHealth(): List<DbHealthItem>

    @GET("api/apps/{appId}/alerts")
    suspend fun getAppAlertsConfig(@Path("appId") appId: String): AppAlertsConfig

    @PUT("api/apps/{appId}/alerts")
    suspend fun saveAppAlertsConfig(@Path("appId") appId: String, @Body body: AppAlertsConfig): Response<Unit>

    @POST("api/apps/{appId}/alerts/test-telegram")
    suspend fun testTelegramAlert(@Path("appId") appId: String): Response<Unit>

    @POST("api/apps/{appId}/alerts/test-whatsgo")
    suspend fun testWhatsgoAlert(@Path("appId") appId: String): Response<Unit>
}
