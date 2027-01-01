package app.thai.extension.playbooks;

import android.content.Context;
import android.content.Intent;

/**
 * Broadcasts each phrase Play Books enqueues for Read Aloud to the
 * VieNeu TTS engine, which synthesizes it ahead of playback. The
 * framework only reveals queued phrases to the engine one at a time,
 * shortly before the previous phrase finishes playing, so without
 * this the engine cannot prefetch.
 */
public final class PrefetchHook {
    private static volatile Context appContext;

    private PrefetchHook() {
    }

    public static void init(Context context) {
        appContext = context.getApplicationContext();
    }

    private static Context context() {
        Context context = appContext;
        if (context != null) {
            return context;
        }
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (application instanceof Context) {
                appContext = ((Context) application).getApplicationContext();
                return appContext;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Called from the speech synthesizer as each phrase is enqueued. */
    public static void onPhrase(String text) {
        Context context = context();
        if (text == null || text.isEmpty()) {
            return;
        }
        if (context == null) {
            android.util.Log.w("BooksPrefetch", "no context for phrase chars=" + text.length());
            return;
        }
        try {
            Intent intent = new Intent("app.vieneu.tts.PREFETCH");
            intent.setPackage("app.vieneu.tts");
            intent.putExtra("text", text);
            context.sendBroadcast(intent);
            Intent telemetry = new Intent("app.vieneu.tts.TELEMETRY");
            telemetry.setPackage("app.vieneu.tts");
            telemetry.putExtra("name", "books-phrase-enqueued");
            telemetry.putExtra("chars", text.length());
            context.sendBroadcast(telemetry);
        } catch (Throwable error) {
            android.util.Log.w("BooksPrefetch", "broadcast failed", error);
        }
    }
}
