package com.naveenapps.expensemanager.core.data.repository.backup

import java.security.Security

/**
 * The other core:data tests run under Robolectric, which installs Conscrypt as the JVM-wide top
 * security provider and leaves it there. Gradle reuses the same JVM, so if a Robolectric test runs
 * first, the JDK's JCE provider check (javax.crypto.JarVerifier) goes through Conscrypt and fails,
 * and every Cipher.getInstance call then throws. These are plain JVM tests, so drop Conscrypt and
 * use the JDK providers, the same way the code runs outside Robolectric. Robolectric adds Conscrypt
 * back for its next test.
 */
actual fun prepareCryptoForTest() {
    Security.getProviders()
        .filter { it.javaClass.name.startsWith("org.conscrypt.") }
        .forEach { Security.removeProvider(it.name) }
}
