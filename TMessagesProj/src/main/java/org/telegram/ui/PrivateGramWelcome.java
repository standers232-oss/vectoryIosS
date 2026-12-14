package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;

public final class PrivateGramWelcome {

    private static final String PREFS = "privategram_prefs";
    private static final String KEY_SHOWN = "welcome_shown_v1";
    private static final String KEY_CRASH = "last_crash";

    private PrivateGramWelcome() {}

    public static void saveCrash(Context ctx, Throwable ex) {
        if (ctx == null || ex == null) return;
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(ex.toString()).append('\n');
            StackTraceElement[] stack = ex.getStackTrace();
            for (int i = 0; i < Math.min(stack.length, 20); i++) {
                sb.append("  at ").append(stack[i].toString()).append('\n');
            }
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CRASH, sb.toString())
                    .commit();
        } catch (Throwable ignored) {}
    }

    public static void maybeShow(BaseFragment fragment) {
        if (fragment == null) return;
        try {
            Activity activity = fragment.getParentActivity();
            if (activity == null || activity.isFinishing()) return;
            SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String crash = prefs.getString(KEY_CRASH, null);
            if (crash != null) {
                prefs.edit().remove(KEY_CRASH).apply();
                AlertDialog.Builder b = new AlertDialog.Builder(activity);
                b.setTitle("Crash Report");
                b.setMessage(crash);
                b.setPositiveButton("OK", null);
                b.show();
                return;
            }
            if (prefs.getBoolean(KEY_SHOWN, false)) {
                return;
            }
            prefs.edit().putBoolean(KEY_SHOWN, true).apply();

            AlertDialog.Builder b = new AlertDialog.Builder(activity);
            b.setTitle("PrivateGram");
            b.setMessage("Добро пожаловать в PrivateGram! Это независимое от Telegram приложение. Оно не нарушает авторские права кроме подписи Gram. Пожалуйста, подписывайтесь на наш телеграм канал");
            b.setPositiveButton("https://t.me/privategram_officiall", (d, w) -> {
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/privategram_officiall")));
                } catch (Throwable ignored) {}
            });
            b.show();
        } catch (Throwable ignored) {}
    }
}
