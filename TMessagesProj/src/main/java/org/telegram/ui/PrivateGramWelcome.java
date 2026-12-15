package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ScaleStateListAnimator;

public final class PrivateGramWelcome {

    private static final String PREFS = "privategram_prefs";
    private static final String KEY_SHOWN = "welcome_shown_v2";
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

            boolean dark = Theme.isCurrentThemeDark();
            int cardBg = dark ? 0xFF171D26 : 0xFFFFFFFF;
            int titleCol = dark ? 0xFFF4F7FB : 0xFF111827;
            int bodyCol = dark ? 0xFFB0BAC9 : 0xFF4B5563;
            int badgeBg = dark ? 0x2238AEEB : 0x182AABEE;

            LinearLayout root = new LinearLayout(activity);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setGravity(Gravity.CENTER_HORIZONTAL);
            root.setPadding(dp(22), dp(24), dp(22), dp(20));

            GradientDrawable cardDrawable = new GradientDrawable();
            cardDrawable.setColor(cardBg);
            cardDrawable.setCornerRadius(dp(26));
            cardDrawable.setStroke(dp(1), dark ? 0x22FFFFFF : 0x14000000);
            root.setBackground(cardDrawable);

            ImageView logo = new ImageView(activity);
            logo.setImageResource(R.drawable.server_owpengram);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            GradientDrawable logoRing = new GradientDrawable();
            logoRing.setColor(badgeBg);
            logoRing.setCornerRadius(dp(22));
            logo.setBackground(logoRing);
            logo.setPadding(dp(10), dp(10), dp(10), dp(10));
            root.addView(logo, LayoutHelper.createLinear(68, 68, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 14));

            TextView badge = new TextView(activity);
            badge.setText("PRIVATEGRAM • INDEPENDENT CLIENT");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            badge.setTypeface(AndroidUtilities.bold());
            badge.setTextColor(0xFF2EA6FF);
            badge.setPadding(dp(12), dp(5), dp(12), dp(5));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(badgeBg);
            pill.setCornerRadius(dp(12));
            badge.setBackground(pill);
            root.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 10));

            TextView title = new TextView(activity);
            title.setText("Добро пожаловать в PrivateGram!");
            title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 20);
            title.setTypeface(AndroidUtilities.bold());
            title.setTextColor(titleCol);
            title.setGravity(Gravity.CENTER);
            root.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

            TextView msg = new TextView(activity);
            msg.setText("Это независимое от Telegram приложение. Оно не нарушает авторские права кроме подписи Gram. Пожалуйста, подписывайтесь на наш телеграм канал");
            msg.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14.5f);
            msg.setLineSpacing(dp(4), 1f);
            msg.setTextColor(bodyCol);
            msg.setGravity(Gravity.CENTER);
            root.addView(msg, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 20));

            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setView(root)
                    .create();
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            TextView cta = new TextView(activity);
            cta.setText("Подписаться • @privategram_officiall");
            cta.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            cta.setTypeface(AndroidUtilities.bold());
            cta.setTextColor(Color.WHITE);
            cta.setGravity(Gravity.CENTER);
            cta.setPadding(dp(16), 0, dp(16), 0);
            GradientDrawable ctaBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xFF36B3F8, 0xFF237CE0});
            ctaBg.setCornerRadius(dp(24));
            cta.setBackground(ctaBg);
            ScaleStateListAnimator.apply(cta, 0.025f, 1.15f);
            cta.setOnClickListener(v -> {
                dialog.dismiss();
                try {
                    Browser.openUrl(activity, "https://t.me/privategram_officiall");
                } catch (Throwable t) {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/privategram_officiall")));
                    } catch (Throwable ignored) {}
                }
            });
            root.addView(cta, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 48, 0, 0, 0, 10));

            TextView closeBtn = new TextView(activity);
            closeBtn.setText("Продолжить");
            closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            closeBtn.setTypeface(AndroidUtilities.bold());
            closeBtn.setTextColor(bodyCol);
            closeBtn.setGravity(Gravity.CENTER);
            GradientDrawable closeBg = new GradientDrawable();
            closeBg.setColor(dark ? 0x16FFFFFF : 0x0C000000);
            closeBg.setCornerRadius(dp(20));
            closeBtn.setBackground(closeBg);
            ScaleStateListAnimator.apply(closeBtn, 0.02f, 1.1f);
            closeBtn.setOnClickListener(v -> dialog.dismiss());
            root.addView(closeBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 42));

            dialog.show();
        } catch (Throwable ignored) {}
    }
}
