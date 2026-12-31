# Patches

> Generated from `patches-list.json` — **v1.0.0-dev.2** (`dev`) · **4 patches** across **1 app** · back to [README](README.md)

---

## Google Play Books (com.google.android.apps.books)

**Supported versions:** `2026.11.27.0`

| Patch | Details |
|---|---|
| **Custom branding** | Renames the app to Play Books Morphe in the launcher. |
| **MicroG support** | Allows the app to work without root by using Morphe MicroG instead of Google Play services. The original package name is kept, so uninstall the stock app before installing the patched app. |
| **TTS prefetch** | Broadcasts queued Read Aloud phrases to the VieNeu TTS engine so it can synthesize ahead of playback, and queues more phrases at a time. |
| **Third-party TTS engines** | Allows Read Aloud to use the preferred text-to-speech engine instead of always using Google TTS. |

---
