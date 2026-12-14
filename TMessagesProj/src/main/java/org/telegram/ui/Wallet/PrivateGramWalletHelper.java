package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.widget.FrameLayout;
import android.widget.Toast;

import org.telegram.ui.ActionBar.AlertDialog;

public final class PrivateGramWalletHelper {

    private static final String PREFS = "gram_card_prefs";
    private static final String KEY_THEME = "card_theme";

    private static final String[] THEME_NAMES = new String[]{
            "Стандартный (Telegram)",
            "Киберпанк (Фиолетовый)",
            "Золотой",
            "Изумрудный",
            "Закат (Коралл)",
            "Карбон (Тёмный)",
            "Океан (Голубой)"
    };

    private static final int[][] THEME_COLORS = new int[][]{
            null,
            new int[]{0xFF6A11CB, 0xFF2575FC},
            new int[]{0xFFD4AF37, 0xFF8B5A2B},
            new int[]{0xFF11998E, 0xFF0F3D2E},
            new int[]{0xFFFF512F, 0xFFDD2476},
            new int[]{0xFF232526, 0xFF0F1012},
            new int[]{0xFF00B4DB, 0xFF004E92}
    };

    private PrivateGramWalletHelper() {}

    public static void applySavedCardStyle(WalletCardComponent card) {
        if (card == null) return;
        Context ctx = card.getContext();
        if (ctx == null) return;
        int theme = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_THEME, 0);
        applyCardStyle(card, theme);
    }

    public static void applyCardStyle(WalletCardComponent card, int theme) {
        if (card == null) return;
        FrameLayout face = card.getFrontFace();
        if (face == null) return;
        if (theme <= 0 || theme >= THEME_COLORS.length || THEME_COLORS[theme] == null) {
            face.setBackground(null);
            return;
        }
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, THEME_COLORS[theme]);
        bg.setCornerRadius(dp(16));
        face.setBackground(bg);
    }

    public static void showCustomizeDialog(Context ctx, WalletCardComponent card) {
        if (ctx == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Кастомизация карточки");
        b.setItems(THEME_NAMES, (dialog, which) -> {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_THEME, which).apply();
            if (card != null) {
                applyCardStyle(card, which);
            }
            Toast.makeText(ctx, "Стиль карточки обновлён", Toast.LENGTH_SHORT).show();
        });
        b.show();
    }
}
