package app.thai.patches.playbooks.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * GooglePlayServicesUtil.isGooglePlayServicesAvailable() in the bundled
 * Play services client library. Adapted from Morphe Patches
 * (app.morphe.patches.shared.misc.gms), GPLv3.
 *
 * MicroG reports an older version code than the client library expects,
 * so without this the app is told Play services must be updated.
 */
internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms")
    )
)

/**
 * GoogleApiAvailability.verifyGooglePlayServicesAvailable() in the bundled
 * client library. Throws when the availability check above fails.
 */
internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available")
)

/**
 * The home screen. Not obfuscated, so it is matched by class and name.
 * The extension account-access check is hooked into its onCreate.
 */
internal object HomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/play/books/home/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)
