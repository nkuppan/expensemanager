package com.naveenapps.expensemanager.core.database

/**
 * Empties every table, as a fresh install has them. Lets code outside core:database (the debug
 * builds' demo data loader) erase the data without depending on Room, which stays internal here.
 */
fun interface DatabaseEraser {
    suspend fun eraseAll()
}
