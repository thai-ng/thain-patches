package app.thai.patches.playbooks.prefetch

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.thai.patches.playbooks.microg.HomeActivityOnCreateFingerprint
import app.thai.patches.playbooks.shared.Constants.COMPATIBILITY_PLAY_BOOKS
import app.thai.patches.playbooks.shared.extensionPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val PREFETCH_HOOK_CLASS =
    "Lapp/thai/extension/playbooks/PrefetchHook;"

/**
 * Lets the VieNeu TTS engine synthesize phrases ahead of playback.
 *
 * Play Books queues phrases in the TTS engine, but Android only
 * reveals them to the engine one at a time, about 500 ms before the
 * previous phrase finishes playing. A slow engine therefore pauses
 * between phrases for its time-to-first-audio. This patch broadcasts
 * each phrase to VieNeu as it is enqueued, and deepens the phrase
 * queue from 3 to 8, so the engine producer thread can fill its
 * cache continuously in the background.
 */
@Suppress("unused")
val ttsPrefetchPatch = patch(
    name = "TTS prefetch",
    description = "Broadcasts queued Read Aloud phrases to the VieNeu " +
        "TTS engine so it can synthesize ahead of playback, and queues " +
        "more phrases at a time."
) {
    compatibleWith(COMPATIBILITY_PLAY_BOOKS)

    dependsOn(extensionPatch)

    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE
        else PatchAvailability.ENABLED
    }

    execute {
        HomeActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $PREFETCH_HOOK_CLASS->init(Landroid/content/Context;)V"
        )

        EnqueuePhraseFingerprint.method.addInstruction(
            0,
            "invoke-static { p1 }, $PREFETCH_HOOK_CLASS->onPhrase(Ljava/lang/String;)V"
        )

        PhraseQueueDepthFingerprint.let {
            val index = it.instructionMatches.first().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            it.method.replaceInstruction(index, "const/16 v$register, 0x8")
        }
    }
}
