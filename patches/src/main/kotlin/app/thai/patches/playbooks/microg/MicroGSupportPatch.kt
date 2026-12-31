package app.thai.patches.playbooks.microg

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.thai.patches.playbooks.shared.Constants.COMPATIBILITY_PLAY_BOOKS
import app.thai.patches.playbooks.shared.Constants.GMS_VENDOR
import app.thai.patches.playbooks.shared.Constants.PLAY_BOOKS_PACKAGE_NAME
import app.thai.patches.playbooks.shared.Constants.PLAY_BOOKS_PACKAGE_SIGNATURE
import app.thai.patches.playbooks.shared.extensionPatch

private const val ACCOUNT_ACCESS_CLASS =
    "Lapp/thai/extension/playbooks/AccountAccess;"
private const val CHOOSE_ACCOUNT_ACTIVITY =
    "app.thai.extension.playbooks.ChooseAccountActivity"

/**
 * Runs Play Books against Morphe MicroG instead of Google Play services,
 * keeping the original package name.
 *
 * Keeping the stock package name is deliberate: Google's OAuth client
 * registration is for com.google.android.apps.books, and MicroG rejects
 * token requests that present a package name the calling UID does not
 * own. The signature half of the registration is covered by the
 * SPOOFED_PACKAGE_SIGNATURE meta-data below. Stock Play Books must be
 * uninstalled first, as the patched app replaces it.
 *
 * Adapted from Morphe Patches' shared MicroG support patch (GPLv3),
 * reduced to what Play Books needs: no package rename, no settings
 * screen, no push-token or Cast handling.
 */
@Suppress("unused")
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Allows the app to work without root by using Morphe MicroG " +
        "instead of Google Play services. The original package name is kept, " +
        "so uninstall the stock app before installing the patched app."
) {
    compatibleWith(COMPATIBILITY_PLAY_BOOKS)

    // Extension with the account-access check and account picker activity.
    dependsOn(extensionPatch)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        // MicroG reports an older version code than the bundled client
        // library expects. Report Play services as available instead.
        GooglePlayUtilityFingerprint.method.returnEarly(0)
        ServiceCheckFingerprint.method.returnEarly()

        // Point every Play services name at Morphe MicroG. The account
        // type is the bare vendor prefix ("com.google" -> "app.morphe").
        val exactReplacements = listOf(
            "com.google" to GMS_VENDOR,
            "com.google.android.gms" to "$GMS_VENDOR.android.gms"
        ) + (GmsStrings.PERMISSIONS + GmsStrings.ACTIONS + GmsStrings.AUTHORITIES)
            .map { it to it.replace("com.google", GMS_VENDOR) }

        replaceStrings(
            exactReplacements.map { (from, to) -> string(from) to to }
        )

        // Content provider URIs of the renamed authorities.
        replaceStrings(
            string("content://", StringComparisonType.STARTS_WITH)
        ) { _, _, string ->
            GmsStrings.AUTHORITIES.firstOrNull { string.startsWith("content://$it") }
                ?.let {
                    string.replace(
                        "content://$it",
                        "content://${it.replace("com.google", GMS_VENDOR)}"
                    )
                }
        }

        // On first launch the MicroG account is not visible to the app and
        // GET_ACCOUNTS is not granted, so the app falls into an add-account
        // loop. The extension requests the permission and shows the system
        // account picker once, which grants visibility.
        HomeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $ACCOUNT_ACCESS_CLASS->ensure(Landroid/app/Activity;)V"
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            // C2DM names in attribute values (permissions, intent actions).
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    val replaced = value.replace(
                        "com.google.android.c2dm",
                        "$GMS_VENDOR.android.c2dm"
                    )
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // Make MicroG visible to the app on Android 11+.
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", "$GMS_VENDOR.android.gms")
            }

            // The stock manifest only declares GET_ACCOUNTS up to API 22,
            // which makes it ungrantable on modern Android. MicroG's
            // accounts provider requires it. Declare it uncapped; the
            // extension requests it at runtime.
            val hasUncappedGetAccounts = manifest.elements("uses-permission").any {
                it.attribute("android:name") == "android.permission.GET_ACCOUNTS" &&
                    it.attribute("android:maxSdkVersion") == null
            }
            if (!hasUncappedGetAccounts) {
                queries.parent!!.insertChild(queries.index + 1, "uses-permission") {
                    setAttribute("android:name", "android.permission.GET_ACCOUNTS")
                }
            }

            val application = manifest.elements("application").first()

            // Original package name and signature for MicroG to present
            // to Google's OAuth servers. The signature is the SHA-1
            // fingerprint as lowercase hex, not the certificate itself.
            application.appendChild("meta-data") {
                setAttribute(
                    "android:name",
                    "$GMS_VENDOR.android.gms.SPOOFED_PACKAGE_NAME"
                )
                setAttribute("android:value", PLAY_BOOKS_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute(
                    "android:name",
                    "$GMS_VENDOR.android.gms.SPOOFED_PACKAGE_SIGNATURE"
                )
                setAttribute("android:value", PLAY_BOOKS_PACKAGE_SIGNATURE)
            }

            // Extension activity that requests GET_ACCOUNTS and shows
            // the system account picker.
            application.appendChild("activity") {
                setAttribute("android:name", CHOOSE_ACCOUNT_ACTIVITY)
                setAttribute("android:exported", "true")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:noHistory", "true")
                setAttribute(
                    "android:theme",
                    "@android:style/Theme.Translucent.NoTitleBar"
                )
            }
        }
    }
}
