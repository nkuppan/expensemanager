package com.naveenapps.expensemanager.core.data.repository.drive

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** A backup file in the app's hidden Google Drive folder. */
data class DriveBackup(
    val id: String,
    val name: String,
    val sizeBytes: Long,
    /** RFC 3339, as Drive returns it. */
    val createdTime: String,
)

@Serializable
internal data class DriveFileDto(
    val id: String,
    val name: String = "",
    val size: String? = null,
    val createdTime: String = "",
) {
    fun toBackup() = DriveBackup(id, name, size?.toLongOrNull() ?: 0L, createdTime)
}

@Serializable
internal data class DriveFileListDto(
    val files: List<DriveFileDto> = emptyList(),
    val nextPageToken: String? = null,
)

/**
 * The parts of the Drive REST v3 API the backup needs that don't touch the network, so they run
 * in plain JVM and iOS tests. Files live in `appDataFolder`: hidden from the user's Drive, readable
 * only by this app, and covered by a non-sensitive scope.
 */
internal object DriveApi {
    const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    const val FILES_URL = "https://www.googleapis.com/drive/v3/files"
    const val UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"
    const val FIELDS = "id,name,size,createdTime"

    private val json = Json { ignoreUnknownKeys = true }

    fun parseList(body: String): DriveFileListDto = json.decodeFromString(body)

    fun parseFile(body: String): DriveFileDto = json.decodeFromString(body)

    /** `multipart/related` body of Drive's simple upload: JSON metadata, then the file's bytes. */
    fun multipartBody(name: String, bytes: ByteArray, boundary: String): ByteArray {
        val metadata = buildJsonObject {
            put("name", name)
            put("parents", buildJsonArray { add("appDataFolder") })
        }.toString()
        val head = "--$boundary\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n$metadata\r\n" +
            "--$boundary\r\nContent-Type: application/octet-stream\r\n\r\n"
        val tail = "\r\n--$boundary--"
        return head.encodeToByteArray() + bytes + tail.encodeToByteArray()
    }
}
