package app.thai.patches.playbooks.shared

import app.morphe.patcher.patch.patch

/** Extension code shared by the Play Books patches. */
internal val extensionPatch = patch {
    extendWith("extensions/extension.mpe")
}
