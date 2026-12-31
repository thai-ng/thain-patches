package app.thai.extension.playbooks;

import android.Manifest;
import android.accounts.Account;
import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

/**
 * Requests GET_ACCOUNTS, then shows the system account picker for the
 * MicroG account type and grants the picked account visibility to this
 * app. Declared in the manifest by the MicroG support patch.
 */
public final class ChooseAccountActivity extends Activity {
    private static final String TAG = "PlayBooksMicroG";
    private static final int REQUEST_CHOOSE = 1;
    private static final int REQUEST_GET_ACCOUNTS = 2;

    private boolean launched;
    private boolean permissionRequested;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            launched = savedInstanceState.getBoolean("launched");
            permissionRequested = savedInstanceState.getBoolean("permissionRequested");
        }
        if (!AccountAccess.hasGetAccounts(this) && !permissionRequested) {
            permissionRequested = true;
            requestPermissions(
                    new String[]{Manifest.permission.GET_ACCOUNTS},
                    REQUEST_GET_ACCOUNTS);
            return;
        }
        proceed();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_GET_ACCOUNTS) {
            boolean granted = grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;
            Log.i(TAG, "GET_ACCOUNTS granted=" + granted);
            proceed();
        }
    }

    private void proceed() {
        if (AccountAccess.hasVisibleAccount(this) || launched) {
            goToBooks();
            return;
        }
        launched = true;
        try {
            Intent picker = AccountManager.newChooseAccountIntent(
                    null, null, new String[]{"app.morphe"},
                    null, null, null, null);
            startActivityForResult(picker, REQUEST_CHOOSE);
        } catch (Throwable t) {
            Log.i(TAG, "account picker failed: " + t);
            goToBooks();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("launched", launched);
        outState.putBoolean("permissionRequested", permissionRequested);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data != null) {
            String name = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
            String type = data.getStringExtra(AccountManager.KEY_ACCOUNT_TYPE);
            if (name != null && type != null) {
                grantVisibility(new Account(name, type));
            }
        }
        Log.i(TAG, "choose-account result=" + resultCode
                + " visible=" + AccountAccess.hasVisibleAccount(this));
        goToBooks();
    }

    private void grantVisibility(Account account) {
        AccountManager accountManager = AccountManager.get(this);
        try {
            if (accountManager.setAccountVisibility(account, getPackageName(),
                    AccountManager.VISIBILITY_USER_MANAGED_VISIBLE)) {
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            accountManager.setAccountVisibility(account, getPackageName(),
                    AccountManager.VISIBILITY_VISIBLE);
        } catch (Throwable ignored) {
        }
    }

    private void goToBooks() {
        Intent books = new Intent();
        books.setClassName(getPackageName(),
                "com.google.android.apps.books.app.BooksActivity");
        books.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        try {
            startActivity(books);
        } catch (Throwable ignored) {
        }
        finish();
    }
}
