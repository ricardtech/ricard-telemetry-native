package com.ricardtech.telemetry.data.prefs

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONObject

class SessionCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("aptabase_cookies", Context.MODE_PRIVATE)
    private val lock = Any()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(lock) {
            val host = url.host
            val existing = loadForHost(host).toMutableMap()
            val now = System.currentTimeMillis()
            for (cookie in cookies) {
                if (cookie.expiresAt <= now) {
                    existing.remove(cookie.name)
                } else {
                    existing[cookie.name] = cookie
                }
            }
            saveForHost(host, existing.values.toList())
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val valid = loadForHost(url.host).values.filter { it.expiresAt > now && it.matches(url) }
            return valid
        }
    }

    fun clear() {
        synchronized(lock) {
            prefs.edit().clear().apply()
        }
    }

    private fun loadForHost(host: String): Map<String, Cookie> {
        val raw = prefs.getString(host, null) ?: return emptyMap()
        val result = mutableMapOf<String, Cookie>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val builder = Cookie.Builder()
                    .name(obj.getString("name"))
                    .value(obj.getString("value"))
                    .domain(obj.getString("domain"))
                    .path(obj.optString("path", "/"))
                    .expiresAt(obj.optLong("expiresAt", Long.MAX_VALUE))
                if (obj.optBoolean("secure", false)) builder.secure()
                if (obj.optBoolean("httpOnly", false)) builder.httpOnly()
                val cookie = builder.build()
                result[cookie.name] = cookie
            }
        }
        return result
    }

    private fun saveForHost(host: String, cookies: List<Cookie>) {
        val arr = JSONArray()
        for (c in cookies) {
            val obj = JSONObject()
                .put("name", c.name)
                .put("value", c.value)
                .put("domain", c.domain)
                .put("path", c.path)
                .put("expiresAt", c.expiresAt)
                .put("secure", c.secure)
                .put("httpOnly", c.httpOnly)
            arr.put(obj)
        }
        prefs.edit().putString(host, arr.toString()).apply()
    }
}
