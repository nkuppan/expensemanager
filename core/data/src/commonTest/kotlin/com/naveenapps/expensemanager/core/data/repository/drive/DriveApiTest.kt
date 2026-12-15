package com.naveenapps.expensemanager.core.data.repository.drive

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DriveApiTest {

    @Test
    fun parsesAFileListAndIgnoresUnknownFields() {
        val page = DriveApi.parseList(
            """{"kind":"drive#fileList","nextPageToken":"t2","files":[
                {"id":"a","name":"x.emb","size":"1024","createdTime":"2026-12-06T10:00:00.000Z","mimeType":"application/octet-stream"},
                {"id":"b","name":"y.emb","createdTime":"2026-12-05T10:00:00.000Z"}]}""",
        )
        assertEquals("t2", page.nextPageToken)
        assertEquals(listOf("a", "b"), page.files.map { it.id })
        assertEquals(1024L, page.files[0].toBackup().sizeBytes)
        assertEquals(0L, page.files[1].toBackup().sizeBytes)
    }

    @Test
    fun anEmptyListHasNoNextPage() {
        val page = DriveApi.parseList("""{"files":[]}""")
        assertTrue(page.files.isEmpty())
        assertNull(page.nextPageToken)
    }

    @Test
    fun multipartBodyHasMetadataThenTheBytesUnchanged() {
        val bytes = byteArrayOf(0, 1, 2, 13, 10, -1, 127)
        val body = DriveApi.multipartBody("""my "backup".emb""", bytes, "BOUNDARY")
        val text = body.decodeToString()

        assertTrue(text.startsWith("--BOUNDARY\r\nContent-Type: application/json; charset=UTF-8\r\n\r\n"))
        assertTrue(text.contains("""{"name":"my \"backup\".emb","parents":["appDataFolder"]}"""))
        assertTrue(text.endsWith("\r\n--BOUNDARY--"))

        // The file's bytes sit between the second header and the closing boundary, byte for byte.
        val header = "--BOUNDARY\r\nContent-Type: application/octet-stream\r\n\r\n".encodeToByteArray()
        val tail = "\r\n--BOUNDARY--".encodeToByteArray()
        val start = indexOf(body, header) + header.size
        assertEquals(bytes.toList(), body.copyOfRange(start, body.size - tail.size).toList())
    }

    private fun indexOf(haystack: ByteArray, needle: ByteArray): Int {
        for (i in 0..haystack.size - needle.size) {
            if (needle.indices.all { haystack[i + it] == needle[it] }) return i
        }
        return -1
    }
}
