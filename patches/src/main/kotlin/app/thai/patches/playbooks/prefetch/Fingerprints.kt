package app.thai.patches.playbooks.prefetch

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string

/**
 * AndroidSpeechSynthesizer.speakPhrase() in Play Books 2026.11.27.0.
 * Obfuscated class and method names, pinned by the NetworkFirst
 * bundle string only this method sets.
 */
internal object EnqueuePhraseFingerprint : Fingerprint(
    definingClass = "Laoaf;",
    name = "e",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("com.google.android.tts:Mode"),
        string("NetworkFirst")
    )
)

/**
 * TextToSpeechController.enqueuePhrases() in Play Books 2026.11.27.0,
 * which keeps at most 3 phrases queued in the TTS engine.
 */
internal object PhraseQueueDepthFingerprint : Fingerprint(
    definingClass = "Laoap;",
    name = "c",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        literal(3)
    )
)
