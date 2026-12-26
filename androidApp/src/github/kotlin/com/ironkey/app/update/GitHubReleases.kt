package com.ironkey.app.update

import com.ironkey.app.BuildConfig
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal data class AppRelease(val tag: String, val notes: String, val size: Long, val sha256: String)

private const val REPOSITORY = "Pyrexus/ironkey"
private fun apkName(tag: String) = "IronKey-$tag-universal.apk"
private const val MAX_APK_BYTES = 5L * 1024 * 1024
private val digestPattern = Regex("sha256:[a-f0-9]{64}")
private val allowedHosts = setOf(
    "api.github.com",
    "github.com",
    "release-assets.githubusercontent.com",
    "objects.githubusercontent.com",
    "github-releases.githubusercontent.com",
)

internal fun checkGitHub(): AppRelease? {
    // /latest omits prereleases, including IronKey's alpha builds.
    val json = ByteArrayOutputStream()
    fetch("https://api.github.com/repos/$REPOSITORY/releases?per_page=30", json, 2L * 1024 * 1024)
    val current = checkNotNull(ReleaseVersion.parse(BuildConfig.VERSION_NAME))
    return JSONArray(json.toString("UTF-8")).objects().mapNotNull { item ->
        val tag = item.optString("tag_name")
        val version = ReleaseVersion.parse(tag) ?: return@mapNotNull null
        if (item.optBoolean("draft")) return@mapNotNull null
        if (!current.canUpgradeTo(version, item.optBoolean("prerelease"))) return@mapNotNull null
        val expectedApk = apkName(tag)
        val apk = item.getJSONArray("assets").objects().firstOrNull {
            it.optString("name") == expectedApk && it.optString("state") == "uploaded"
        } ?: return@mapNotNull null
        version to (item to apk)
    }.maxByOrNull { it.first }?.second?.let { (item, apk) ->
        val digest = apk.getString("digest")
        val size = apk.getLong("size")
        require(digestPattern.matches(digest) && size in 1..MAX_APK_BYTES)
        val notes = if (item.isNull("body")) "" else item.getString("body").trim()
        AppRelease(item.getString("tag_name"), notes, size, digest.substringAfter(':'))
    }
}

internal fun downloadApk(release: AppRelease, output: OutputStream, checkActive: () -> Unit) {
    // Construct the URL from the validated tag and the exact distribution, never an arbitrary asset URL.
    val url = "https://github.com/$REPOSITORY/releases/download/${release.tag}/${apkName(release.tag)}"
    fetch(url, output, release.size, checkActive)
}

private fun JSONArray.objects() = (0 until length()).asSequence().map { getJSONObject(it) }

private fun fetch(address: String, output: OutputStream, limit: Long, checkActive: () -> Unit = {}) {
    var url = URL(address)
    repeat(4) {
        checkActive()
        require(url.protocol == "https" && url.host in allowedHosts && url.port in setOf(-1, 443))
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = 10_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("User-Agent", "IronKey-Updater")
            when (connection.responseCode) {
                200 -> {
                    connection.inputStream.use { input ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var count = 0L
                        while (true) {
                            checkActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            count += read
                            if (count > limit) throw IOException("Response too large")
                            output.write(buffer, 0, read)
                        }
                    }
                    return
                }
                301, 302, 303, 307, 308 -> url = URL(url, connection.getHeaderField("Location"))
                else -> throw IOException("GitHub request failed")
            }
        } finally {
            connection.disconnect()
        }
    }
    throw IOException("Too many redirects")
}
