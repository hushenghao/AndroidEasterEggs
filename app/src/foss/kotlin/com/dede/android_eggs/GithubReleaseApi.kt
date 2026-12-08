package com.dede.android_eggs

import android.util.Log
import com.dede.android_eggs.flavor.LatestVersion
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.expectSuccess
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.headers
import io.ktor.client.request.request
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders.Accept
import io.ktor.http.HttpHeaders.UserAgent
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Fetches the latest release from the GitHub repository.
 */
object GithubReleaseApi {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/hushenghao/AndroidEasterEggs/releases/latest"

    private val KtorClient = HttpClient {
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("KtorClient", message)
                }
            }
            level = LogLevel.HEADERS
        }
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
            connectTimeoutMillis = 10_000
            socketTimeoutMillis = 10_000
        }
    }

    private suspend inline fun <reified T> HttpClient.simpleRequest(block: HttpRequestBuilder.() -> Unit): Result<T> {
        try {
            val response = request {
                expectSuccess = false
                block()
            }
            if (response.status != OK) {
                val error = IOException("Unexpected response status: ${response.status}")
                Log.w("GithubReleaseApi", error.message, error)
                return Result.failure(error)
            }
            return Result.success(response.body<T>())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("GithubReleaseApi", "Request failed: ${e.message}", e)
            return Result.failure(e)
        }
    }

    suspend fun fetchLatestVersion(): Result<LatestVersion> {
        val result = KtorClient.simpleRequest<GitHubLatestRelease> {
            method = HttpMethod.Get
            url(LATEST_RELEASE_URL)
            headers {
                append(Accept, "application/vnd.github+json")
                append(UserAgent, "AndroidEasterEggs/${BuildConfig.VERSION_NAME}")
                append("X-GitHub-Api-Version", "2022-11-28")
            }
        }
        return result.mapCatching {
            it.toLatestVersion() ?: throw IOException("No APK asset found in the latest release")
        }
    }
}

@Serializable
private data class GitHubLatestRelease(
    @SerialName("html_url")
    val htmlUrl: String,
    @SerialName("tag_name")
    val tagName: String,
    val assets: List<Asset> = emptyList(),
    @SerialName("body")
    val changelog: String? = null,
) {
    @Serializable
    data class Asset(
        @SerialName("browser_download_url")
        val downloadUrl: String,
        val name: String,
        @SerialName("content_type")
        val contentType: String? = null,
    )

    fun toLatestVersion(): LatestVersion? {
        val apkAsset =
            assets.firstOrNull { it.contentType == "application/vnd.android.package-archive" }
                ?: assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
        if (apkAsset == null) {
            return null
        }
        return LatestVersion(
            versionName = tagName,
            pageUrl = htmlUrl,
            downloadUrl = apkAsset.downloadUrl,
            changelog = changelog.orEmpty(),
        )
    }
}
