package com.naveenapps.expensemanager.core.data.repository.backup

import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/**
 * Naming, recognition and retention for backups the app writes itself (shared since OpenSpec change
 * add-ios-auto-backup). Names carry a sortable local-time timestamp (Western digits, since they're
 * parsed back), and a prefix that manual backups
 * ("expense-manager-<timestamp>...") never start with, so pruning can't delete them.
 */
internal object AutoBackupFiles {

    const val PREFIX = "expense-manager-auto-"

    /** "Back up now" uses the same name as a backup file saved with the picker. */
    const val MANUAL_PREFIX = "expense-manager-"
    const val EXTENSION = "sqlite3.aes"

    private val TIMESTAMP = Regex("""\d{4}-\d{2}-\d{2}-\d{6}""")

    fun fileName(date: Instant): String = "$PREFIX${stamp(date)}.$EXTENSION"

    fun manualFileName(date: Instant): String = "$MANUAL_PREFIX${stamp(date)}.$EXTENSION"

    /** "yyyy-MM-dd-HHmmss" in the device's time zone, as Android's java.text formatter wrote it. */
    private fun stamp(date: Instant, zone: TimeZone = TimeZone.currentSystemDefault()): String {
        val time = date.toLocalDateTime(zone)
        fun two(value: Int) = value.toString().padStart(2, '0')
        return "${time.year.toString().padStart(4, '0')}-${two(time.month.ordinal + 1)}-${two(time.day)}-" +
            "${two(time.hour)}${two(time.minute)}${two(time.second)}"
    }

    /** What a backup's name says about it, or null for files the app didn't write. */
    fun parse(name: String): Parsed? {
        val (isAuto, start) = when {
            isAutoBackup(name) -> true to PREFIX.length
            name.startsWith(MANUAL_PREFIX) && TIMESTAMP.matchesAt(name, MANUAL_PREFIX.length) -> false to MANUAL_PREFIX.length
            else -> return null
        }
        val createdAt = parseStamp(name.substring(start, start + TIMESTAMP_LENGTH)) ?: return null
        return Parsed(isAuto = isAuto, createdAt = createdAt)
    }

    data class Parsed(val isAuto: Boolean, val createdAt: Long)

    /** Epoch millis of a "yyyy-MM-dd-HHmmss" local time, or null when it isn't a real time (not lenient). */
    private fun parseStamp(stamp: String, zone: TimeZone = TimeZone.currentSystemDefault()): Long? = runCatching {
        val number = { from: Int, to: Int -> stamp.substring(from, to).toInt() }
        LocalDateTime(number(0, 4), number(5, 7), number(8, 10), number(11, 13), number(13, 15), number(15, 17))
            .toInstant(zone)
            .toEpochMilliseconds()
    }.getOrNull()

    /**
     * True for files this feature created. Only the prefix and timestamp are checked: some
     * storage providers append " (1)" or their own extension to the name they're given.
     */
    fun isAutoBackup(name: String): Boolean = name.startsWith(PREFIX) &&
        TIMESTAMP.matchesAt(name, PREFIX.length)

    /** Automatic backups beyond the newest [keep], oldest last in the result's order. */
    fun toDelete(names: List<String>, keep: Int): List<String> = names
        .filter(::isAutoBackup)
        .sortedByDescending { it.substring(PREFIX.length, PREFIX.length + TIMESTAMP_LENGTH) }
        .drop(keep.coerceAtLeast(0))

    private const val TIMESTAMP_LENGTH = 17
}
