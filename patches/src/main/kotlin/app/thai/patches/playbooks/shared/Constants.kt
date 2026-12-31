package app.thai.patches.playbooks.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PLAY_BOOKS_PACKAGE_NAME = "com.google.android.apps.books"

    /**
     * SHA-1 of the original Google signing certificate, as hex.
     * Morphe MicroG presents this to Google's OAuth servers, which
     * have it registered for the Play Books package name.
     */
    const val PLAY_BOOKS_PACKAGE_SIGNATURE = "38918a453d07199354f8b19af05ec6562ced5788"

    /** Morphe MicroG 8.0+ vendor prefix. */
    const val GMS_VENDOR = "app.morphe"

    val COMPATIBILITY_PLAY_BOOKS = Compatibility(
        name = "Google Play Books",
        packageName = PLAY_BOOKS_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        // SHA-256 of the certificate the original app is signed with
        // (apksigner verify --print-certs).
        signatures = setOf(
            "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053"
        ),
        targets = listOf(
            AppTarget(version = "2026.11.27.0"),
            AppTarget(version = null, isExperimental = true)
        )
    )
}
