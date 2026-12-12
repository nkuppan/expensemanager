package com.naveenapps.expensemanager.core.repository

/**
 * Reads a contact the user picked in the system contact picker (People & debts → Lent / Borrowed).
 * On Android the picker grants access to that one contact, so the app needs no contacts permission.
 * Nothing is kept: the caller stores only the name, like a typed one.
 */
interface ContactRepository {
    /** The picked contact's display name (the picker's result Uri as a string); null if unreadable or blank. */
    suspend fun displayName(contactUri: String): String?
}
