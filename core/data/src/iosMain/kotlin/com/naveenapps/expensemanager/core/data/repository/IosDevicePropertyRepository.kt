package com.naveenapps.expensemanager.core.data.repository

import com.naveenapps.expensemanager.core.repository.DevicePropertyRepository
import com.naveenapps.expensemanager.core.repository.RegionGuess
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.cinterop.useContents
import platform.Foundation.NSBundle
import platform.Foundation.NSLocale
import platform.Foundation.NSProcessInfo
import platform.Foundation.countryCode
import platform.Foundation.currentLocale
import platform.posix.uname
import platform.posix.utsname

/**
 * Device and app details on iOS, from Foundation and the system (no UIKit, so tests can use it too;
 * OpenSpec change add-ios-platform-repositories, design D3). iOS has no SIM or network country API
 * since iOS 16, so the only region guess is the region setting.
 */
@OptIn(ExperimentalForeignApi::class)
class IosDevicePropertyRepository : DevicePropertyRepository {

    /** The hardware model, e.g. "iPhone15,2" ("arm64" on the simulator). */
    override fun getDeviceName(): String = memScoped {
        val info = alloc<utsname>()
        if (uname(info.ptr) == 0) info.machine.toKString() else ""
    }

    override fun getDeviceBrandName(): String = "Apple"

    override fun getDeviceOsVersion(): String = NSProcessInfo.processInfo.operatingSystemVersion.useContents {
        "$majorVersion.$minorVersion.$patchVersion"
    }

    override fun getDeviceOsVersionNumber(): String = getDeviceOsVersion()

    override fun getAppVersion(): String = NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

    override fun getRegionCountryCodes(): List<RegionGuess> = listOfNotNull(
        NSLocale.currentLocale.countryCode
            ?.uppercase()
            ?.takeIf { it.length == 2 }
            ?.let { RegionGuess(it, "locale") },
    )
}
