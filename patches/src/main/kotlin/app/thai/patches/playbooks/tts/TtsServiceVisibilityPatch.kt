package app.thai.patches.playbooks.tts

import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.thai.patches.playbooks.shared.Constants.COMPATIBILITY_PLAY_BOOKS

/**
 * Play Books does not declare the TTS_SERVICE intent in its manifest
 * <queries>, so Android package visibility hides third-party TTS
 * engines from it. The framework then falls back to the preinstalled
 * Google TTS engine even when another engine is the preferred one,
 * and Read Aloud never uses the chosen engine.
 *
 * Declaring the intent makes sideloaded engines visible, as the
 * Android documentation for TTS clients requires.
 */
@Suppress("unused")
val ttsServiceVisibilityPatch = patch(
    name = "Third-party TTS engines",
    description = "Allows Read Aloud to use the preferred text-to-speech " +
        "engine instead of always using Google TTS."
) {
    compatibleWith(COMPATIBILITY_PLAY_BOOKS)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.appendChild("queries")

            val alreadyDeclared = queries.children("intent").any { intent ->
                intent.children("action").any {
                    it.attribute("android:name") ==
                        "android.intent.action.TTS_SERVICE"
                }
            }
            if (!alreadyDeclared) {
                queries.appendChild("intent") {
                    appendChild("action") {
                        setAttribute(
                            "android:name",
                            "android.intent.action.TTS_SERVICE"
                        )
                    }
                }
            }
        }
    }
}
