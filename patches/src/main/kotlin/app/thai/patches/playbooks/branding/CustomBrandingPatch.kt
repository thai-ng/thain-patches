package app.thai.patches.playbooks.branding

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.thai.patches.playbooks.shared.Constants.COMPATIBILITY_PLAY_BOOKS

/**
 * Renames the app in the launcher so the patched build is told apart
 * from a stock install. The package name is unchanged either way.
 */
@Suppress("unused")
val customBrandingPatch = patch(
    name = "Custom branding",
    description = "Renames the app to Play Books Morphe in the launcher.",
    default = false
) {
    compatibleWith(COMPATIBILITY_PLAY_BOOKS)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first()
                .setAttribute("android:label", "Play Books Morphe")
            manifest.elements("activity-alias").forEach { alias ->
                val hasLauncher = alias.children("intent-filter").any { filter ->
                    filter.children("category").any {
                        it.attribute("android:name") ==
                            "android.intent.category.LAUNCHER"
                    }
                }
                if (hasLauncher) {
                    alias.setAttribute("android:label", "Play Books Morphe")
                }
            }
        }
    }
}
