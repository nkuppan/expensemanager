package com.naveenapps.expensemanager.core.data.repository.drive

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A Drive call that didn't succeed. [code] is the HTTP status. */
class DriveException(val code: Int, message: String) : Exception("Drive $code: $message") {
    /** The access token was rejected or has expired: ask for authorization again. */
    val isUnauthorized: Boolean get() = code == 401

    /** The user's Drive is full (Drive answers 403 with a storage reason). */
    val isStorageFull: Boolean get() = code == 403 && message.orEmpty().contains("storageQuotaExceeded")
}

/**
 * Talks to the app's hidden Drive folder with an OAuth [accessToken] that has [DriveApi.SCOPE].
 * HttpURLConnection on purpose: the spike needs no HTTP library, and the calls are four short
 * requests. Not for large files yet: uploads are one request (simple multipart), so a backup with
 * many images should move to Drive's resumable upload before this ships.
 */
class DriveAppDataClient(private val accessToken: String) {

    suspend fun list(): List<DriveBackup> = withContext(Dispatchers.IO) {
        val result = mutableListOf<DriveBackup>()
        var pageToken: String? = null
        do {
            val query = buildString {
                append("spaces=appDataFolder&orderBy=createdTime%20desc&pageSize=100")
                append("&fields=").append(encode("nextPageToken,files(${DriveApi.FIELDS})"))
                if (pageToken != null) append("&pageToken=").append(encode(pageToken))
            }
            val page = DriveApi.parseList(request("${DriveApi.FILES_URL}?$query", "GET").decodeToString())
            result += page.files.map { it.toBackup() }
            pageToken = page.nextPageToken
        } while (pageToken != null)
        result
    }

    suspend fun upload(name: String, bytes: ByteArray): DriveBackup = withContext(Dispatchers.IO) {
        val boundary = "em-" + UUID.randomUUID()
        val body = DriveApi.multipartBody(name, bytes, boundary)
        val url = "${DriveApi.UPLOAD_URL}?uploadType=multipart&fields=${encode(DriveApi.FIELDS)}"
        DriveApi.parseFile(
            request(url, "POST", body, "multipart/related; boundary=$boundary").decodeToString(),
        ).toBackup()
    }

    suspend fun download(id: String): ByteArray = withContext(Dispatchers.IO) {
        request("${DriveApi.FILES_URL}/${encode(id)}?alt=media", "GET")
    }

    suspend fun delete(id: String) {
        withContext(Dispatchers.IO) { request("${DriveApi.FILES_URL}/${encode(id)}", "DELETE") }
    }

    private fun request(url: String, method: String, body: ByteArray? = null, contentType: String? = null): ByteArray {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("Authorization", "Bearer $accessToken")
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", contentType)
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val message = connection.errorStream?.use { it.readBytes().decodeToString() }.orEmpty()
                throw DriveException(code, message.take(MAX_ERROR_CHARS))
            }
            return connection.inputStream.use { it.readBytes() }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private companion object {
        const val TIMEOUT_MILLIS = 30_000
        const val MAX_ERROR_CHARS = 500
    }
}
