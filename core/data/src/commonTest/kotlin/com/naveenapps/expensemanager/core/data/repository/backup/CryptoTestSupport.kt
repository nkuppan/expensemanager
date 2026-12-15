package com.naveenapps.expensemanager.core.data.repository.backup

/**
 * Makes the platform's crypto usable in plain unit tests: on the JVM, removes the Conscrypt
 * provider Robolectric leaves installed JVM-wide (see the actual); nothing on iOS.
 */
expect fun prepareCryptoForTest()
