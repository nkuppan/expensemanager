package com.naveenapps.expensemanager.core.data.repository

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import com.naveenapps.expensemanager.core.repository.ContactRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads the display name of the contact returned by `ActivityResultContracts.PickContact`. The
 * picker's temporary grant covers this query, so no READ_CONTACTS permission is declared.
 */
class ContactRepositoryImpl(private val context: Context) : ContactRepository {

    override suspend fun displayName(contactUri: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.query(
                Uri.parse(contactUri),
                arrayOf(ContactsContract.Contacts.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
    }
}
