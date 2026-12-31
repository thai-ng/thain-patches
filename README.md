# Thain Patches

Morphe patches for Google Play Books (`com.google.android.apps.books`).

## Add to Morphe Manager

[Add this source to Morphe](https://morphe.software/add-source?github=thai-ng/thain-patches),
or add `https://github.com/thai-ng/thain-patches` under
**Sources → + → Remote** in Morphe Manager.

## Patches

| Patch | What it does |
|---|---|
| MicroG support | Runs the app against [Morphe MicroG](https://github.com/MorpheApp/MicroG-RE) instead of Google Play services, keeping the original package name. |
| Third-party TTS engines | Declares the `TTS_SERVICE` intent in the manifest queries so Read Aloud can see and use the preferred text-to-speech engine instead of always falling back to Google TTS. |
| TTS prefetch | Broadcasts queued Read Aloud phrases to the [VieNeu TTS](https://github.com/thai-ng/thain-patches) engine as they are enqueued and deepens the phrase queue, so the engine can synthesize ahead of playback instead of pausing between phrases. |
| Custom branding | Optional. Renames the app to "Play Books Morphe" in the launcher. |

Tested with Play Books **2026.11.27.0** and Morphe MicroG 8.0.

## Notes

- The original package name is kept, because Google's OAuth client
  registration is for `com.google.android.apps.books` and MicroG
  rejects token requests presenting a package name the caller does
  not own. Uninstall the stock app before installing the patched app.
- On first launch, allow the contacts/accounts permission and pick
  your MicroG account once. The account is not visible to the app
  until then, and the app otherwise loops on its add-account screen.
- Purchased DRM books may not license under MicroG. Uploaded books
  work, including Read Aloud with a third-party TTS engine.

## Building

Requires JDK 21, the Android SDK, and a GitHub token with
`read:packages` (the Morphe patcher dependencies are on GitHub
Packages), as `GITHUB_ACTOR` + `GITHUB_TOKEN`:

```sh
./gradlew :patches:buildAndroid :patches:generatePatchesList
```

The bundle is written to `patches/build/libs/patches-*.mpp`.
Releases are built by the release workflow; do not upload releases
by hand.

Based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
The MicroG string sets and service-check fingerprints are adapted
from [Morphe Patches](https://github.com/MorpheApp/morphe-patches).

Licensed under the [GNU General Public License v3.0](LICENSE).
Not affiliated with Google or the Morphe project.
