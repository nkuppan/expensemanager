package com.naveenapps.expensemanager.feature.reminder

/** Phone makers whose battery savers often stop background work (dontkillmyapp.com pages). */
internal enum class PhoneBrand(val displayName: String, val slug: String) {
    XIAOMI("Xiaomi, Redmi and POCO", "xiaomi"),
    SAMSUNG("Samsung", "samsung"),
    ONEPLUS("OnePlus", "oneplus"),
    OPPO("OPPO", "oppo"),
    REALME("realme", "realme"),
    VIVO("vivo and iQOO", "vivo"),
    HUAWEI("Huawei and Honor", "huawei"),
    ASUS("ASUS", "asus"),
    MEIZU("Meizu", "meizu"),
    NOKIA("Nokia", "nokia"),
    SONY("Sony", "sony"),
    LENOVO("Lenovo and Motorola", "lenovo"),
    ;

    companion object {
        /** The brand for a device maker name (Android's Build.MANUFACTURER), or null. */
        fun fromManufacturer(manufacturer: String): PhoneBrand? = when (manufacturer.lowercase()) {
            "xiaomi", "redmi", "poco" -> XIAOMI
            "samsung" -> SAMSUNG
            "oneplus" -> ONEPLUS
            "oppo" -> OPPO
            "realme" -> REALME
            "vivo", "iqoo" -> VIVO
            "huawei", "honor" -> HUAWEI
            "asus" -> ASUS
            "meizu" -> MEIZU
            "hmd global", "nokia" -> NOKIA
            "sony" -> SONY
            "lenovo", "motorola" -> LENOVO
            else -> null
        }
    }
}
