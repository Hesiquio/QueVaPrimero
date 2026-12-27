package com.quevaprimero.app.data.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersion: String,
    val tagName: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val releasePageUrl: String,
    val directApkUrl: String
)

object UpdateChecker {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Hesiquio/QueVaPrimero/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    fun normalizeVersion(raw: String): String =
        raw.trim().removePrefix("v").removePrefix("V")

    fun isNewerVersion(remoteTagOrVersion: String, currentVersion: String): Boolean {
        val remoteParts = normalizeVersion(remoteTagOrVersion).split(".").map { it.toIntOrNull() ?: 0 }
        val currentParts = normalizeVersion(currentVersion).split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    /**
     * Checks GitHub Releases API for a newer version.
     * Returns null silently if already up-to-date or if the device is offline.
     */
    suspend fun checkForUpdate(currentVersion: String): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "QueVaPrimero/$currentVersion")
            }
            try {
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}")
                }
                val raw = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                val root = json.parseToJsonElement(raw).jsonObject
                val tag = root["tag_name"]?.jsonPrimitive?.content ?: return@runCatching null
                if (!isNewerVersion(tag, currentVersion)) {
                    return@runCatching null
                }

                val name = root["name"]?.jsonPrimitive?.content?.ifBlank { "QueVaPrimero $tag" }
                    ?: "QueVaPrimero $tag"
                val body = root["body"]?.jsonPrimitive?.content.orEmpty()
                val htmlUrl = root["html_url"]?.jsonPrimitive?.content
                    ?: "https://github.com/Hesiquio/QueVaPrimero/releases/latest"

                // Prefer attached GitHub release APK asset if present; fallback to tagged raw APK path or release page
                val assetApkUrl = root["assets"]?.jsonArray
                    ?.firstOrNull { el ->
                        val fname = el.jsonObject["name"]?.jsonPrimitive?.content.orEmpty()
                        fname.endsWith(".apk", ignoreCase = true)
                    }
                    ?.jsonObject
                    ?.get("browser_download_url")
                    ?.jsonPrimitive
                    ?.content

                val directApk = assetApkUrl
                    ?: "https://github.com/Hesiquio/QueVaPrimero/raw/$tag/releases/QueVaPrimero-$tag-release.apk"

                AppUpdateInfo(
                    latestVersion = normalizeVersion(tag),
                    tagName = tag,
                    releaseTitle = name,
                    releaseNotes = body.take(900),
                    releasePageUrl = htmlUrl,
                    directApkUrl = directApk
                )
            } finally {
                conn.disconnect()
            }
        }
    }
}
