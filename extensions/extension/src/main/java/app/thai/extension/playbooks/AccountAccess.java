package app.thai.extension.playbooks;

import android.Manifest;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;

/**
 * First-launch account access for the MicroG support patch.
 *
 * Play Books reads the account list through MicroG's accounts provider,
 * which requires the GET_ACCOUNTS permission, and the MicroG account is
 * not visible to the app until it is picked once in the system account
 * picker. Without both, the app loops on its add-account screen.
 */
public final class AccountAccess {
    private static boolean triggered;

    private AccountAccess() {
    }

    static boolean hasVisibleAccount(Context context) {
        try {
            return AccountManager.get(context)
                    .getAccountsByType("app.morphe").length > 0;
        } catch (Throwable ignored) {
            // Do not block the app if the check itself fails.
            return true;
        }
    }

    static boolean hasGetAccounts(Context context) {
        try {
            return context.checkSelfPermission(Manifest.permission.GET_ACCOUNTS)
                    == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static boolean ready(Context context) {
        return hasVisibleAccount(context) && hasGetAccounts(context);
    }

    /** Called from the home activity onCreate by the patch. */
    public static synchronized void ensure(final Activity activity) {
        PrefetchHook.init(activity);
        if (triggered || ready(activity)) {
            return;
        }
        SharedPreferences prefs = activity.getSharedPreferences(
                "account-access", Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (now - prefs.getLong("last-trigger", 0) < 60000) {
            return;
        }
        triggered = true;
        prefs.edit().putLong("last-trigger", now).apply();

        // Delay so the picker comes up in front of the add-account
        // screen the app shows when no account is visible yet.
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (ready(activity)) {
                return;
            }
            Intent intent = new Intent();
            intent.setClassName(activity.getPackageName(),
                    "app.thai.extension.playbooks.ChooseAccountActivity");
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                activity.startActivity(intent);
            } catch (Throwable ignored) {
            }
        }, 1500);
    }
}
