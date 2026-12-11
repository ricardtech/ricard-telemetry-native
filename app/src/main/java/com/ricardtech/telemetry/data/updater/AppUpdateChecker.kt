package com.ricardtech.telemetry.data.updater

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.ricardtech.telemetry.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val versionCode: Long,
    val versionName: String,
    val downloadUrl: String,
    val updateUrl: String,
    val description: String,
    val hasUpdate: Boolean
)

object AppUpdateChecker {
    private const val API_URL = "https://loja.ricardtv.top/app/version?package=com.ricardtech.telemetry"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun getCurrentVersionCode(context: Context): Long = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
        else @Suppress("DEPRECATION") info.versionCode.toLong()
    }.getOrDefault(BuildConfig.VERSION_CODE.toLong())

    fun getCurrentVersionName(context: Context): String = runCatching {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        info.versionName?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
    }.getOrDefault(BuildConfig.VERSION_NAME)

    suspend fun checkForUpdates(context: Context): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val currentCode = getCurrentVersionCode(context)
            val currentName = getCurrentVersionName(context).trim()

            val request = Request.Builder()
                .url(API_URL)
                .header("User-Agent", "RicardTelemetry-Android/$currentName")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("HTTP ${response.code} ao consultar a Loja de APK")
                    )
                }
                val body = response.body?.string()
                    ?: return@withContext Result.failure(Exception("Resposta vazia da Loja de APK"))
                val json = JSONObject(body)

                val remoteCode = json.optLong("versionCode", 0L)
                val remoteName = json.optString("versionName", "").trim()
                val downloadUrl = json.optString("downloadUrl", "").trim()
                val updateUrl = json.optString("updateUrl", "").trim()
                val desc = json.optString("description_update", "").trim()

                val hasUpdate = isNewer(currentCode, currentName, remoteCode, remoteName)
                Result.success(
                    AppUpdateInfo(
                        versionCode = remoteCode,
                        versionName = remoteName,
                        downloadUrl = downloadUrl,
                        updateUrl = updateUrl,
                        description = desc,
                        hasUpdate = hasUpdate
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun isNewer(
        currentCode: Long,
        currentName: String,
        remoteCode: Long,
        remoteName: String
    ): Boolean {
        if (remoteCode > currentCode) return true
        if (remoteName.isBlank() || currentName.equals(remoteName, ignoreCase = true)) return false
        val cur = currentName.split(".").mapNotNull { it.filter(Char::isDigit).toLongOrNull() }
        val rem = remoteName.split(".").mapNotNull { it.filter(Char::isDigit).toLongOrNull() }
        val maxLen = maxOf(cur.size, rem.size)
        for (i in 0 until maxLen) {
            val c = cur.getOrElse(i) { 0L }
            val r = rem.getOrElse(i) { 0L }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}
