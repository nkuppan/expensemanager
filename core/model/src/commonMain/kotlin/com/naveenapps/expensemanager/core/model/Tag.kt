package com.naveenapps.expensemanager.core.model

import kotlin.time.Instant

/**
 * A label the user puts on transactions to group them across categories ("Goa trip", "Office").
 * A transaction can have any number of tags. Names are unique, ignoring case.
 */
data class Tag(
    val id: String,
    val name: String,
    val createdOn: Instant,
    val updatedOn: Instant,
)

/** A tag and how many transactions have it, for the Tags page. */
data class TagUsage(
    val tag: Tag,
    val transactionCount: Int,
)

/** The longest tag name; the name fields stop there. */
const val TAG_NAME_MAX_LENGTH = 30

private val WHITESPACE = Regex("\\s+")

/**
 * A typed tag name as it's stored: no "#" in front (people type "#trip", and lists show the "#"
 * themselves), single spaces, at most [TAG_NAME_MAX_LENGTH] characters. Empty when nothing is left.
 */
fun String.toTagName(): String = trim()
    .trimStart('#')
    .replace(WHITESPACE, " ")
    .trim()
    .take(TAG_NAME_MAX_LENGTH)
    .trim()
