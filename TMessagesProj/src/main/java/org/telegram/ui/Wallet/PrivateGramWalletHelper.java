package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Arrays;

public final class PrivateGramWalletHelper {

    private static final String PREFS = "gram_card_prefs";
    private static final String KEY_THEME = "card_theme";
    private static final String KEY_STICKERS = "card_stickers";
    private static final int MAX_STICKERS = 4;

    private static final String[] THEME_NAMES = new String[]{
            "Стандартный (Telegram)",
            "Киберпанк (Фиолетовый)",
            "Золотой (Премиум)",
            "Изумрудный",
            "Закат (Коралл)",
            "Карбон (Тёмный)",
            "Океан (Голубой)",
            "Вишнёвый неон"
    };

    private static final int[][] THEME_COLORS = new int[][]{
            null,
            new int[]{0xFF6A11CB, 0xFF2575FC},
            new int[]{0xFFD4AF37, 0xFF8B5A2B},
            new int[]{0xFF11998E, 0xFF0F3D2E},
            new int[]{0xFFFF512F, 0xFFDD2476},
            new int[]{0xFF232526, 0xFF0F1012},
            new int[]{0xFF00B4DB, 0xFF004E92},
            new int[]{0xFFFC466B, 0xFF3F5EFB}
    };

    private static final String[] STICKER_CATALOG = new String[]{
            "💎", "🔥", "🚀", "⚡", "👑", "⭐",
            "❄️", "🐉", "💰", "🎯", "🛸", "🦋",
            "💎✨", "🌙", "🍒", "🪽"
    };

    private static final String[] STICKER_LABELS = new String[]{
            "💎 Алмаз", "🔥 Огонь", "🚀 Ракета", "⚡ Молния", "👑 Корона", "⭐ Звезда",
            "❄️ Снежинка", "🐉 Дракон", "💰 Мешок Gram", "🎯 Мишень", "🛸 НЛО", "🦋 Бабочка",
            "✨ Искры", "🌙 Луна", "🍒 Вишня", "🪽 Крыло"
    };

    private static final int[][] STICKER_SLOTS = new int[][]{
            // gravity, marginLeftDp, marginTopDp, marginRightDp, marginBottomDp, rotationDeg, sizeDp
            {Gravity.TOP | Gravity.RIGHT, 0, 14, 18, 0, 12, 30},
            {Gravity.BOTTOM | Gravity.RIGHT, 0, 0, 56, 14, -10, 28},
            {Gravity.TOP | Gravity.RIGHT, 0, 20, 62, 0, -14, 24},
            {Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 14, 8, 26}
    };

    private PrivateGramWalletHelper() {}

    public static void applySavedCardStyle(WalletCardComponent card) {
        if (card == null) return;
        Context ctx = card.getContext();
        if (ctx == null) return;
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int theme = prefs.getInt(KEY_THEME, 0);
        applyCardStyle(card, theme);
        applySavedStickers(card, prefs);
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
        bg.setStroke(dp(1), 0x26FFFFFF);
        face.setBackground(bg);
    }

    private static ArrayList<String> loadStickers(SharedPreferences prefs) {
        ArrayList<String> list = new ArrayList<>();
        String raw = prefs.getString(KEY_STICKERS, "");
        if (!TextUtils.isEmpty(raw)) {
            for (String part : raw.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) {
                    list.add(trimmed);
                    if (list.size() >= MAX_STICKERS) break;
                }
            }
        }
        return list;
    }

    private static void saveStickers(Context ctx, ArrayList<String> stickers) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STICKERS, TextUtils.join(",", stickers))
                .apply();
    }

    public static void applySavedStickers(WalletCardComponent card, SharedPreferences prefs) {
        if (card == null || prefs == null) return;
        FrameLayout layer = card.getPgStickersLayer();
        if (layer == null) return;
        layer.removeAllViews();
        ArrayList<String> stickers = loadStickers(prefs);
        for (int i = 0; i < stickers.size() && i < STICKER_SLOTS.length; i++) {
            String emoji = stickers.get(i);
            int[] slot = STICKER_SLOTS[i];
            TextView tv = new TextView(card.getContext());
            tv.setText("💎✨".equals(emoji) ? "✨" : emoji);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, slot[6]);
            tv.setAlpha(0.92f);
            tv.setRotation(slot[5]);
            tv.setShadowLayer(dp(4), 0, dp(2), 0x55000000);
            layer.addView(tv, LayoutHelper.createFrame(
                    LayoutHelper.WRAP_CONTENT,
                    LayoutHelper.WRAP_CONTENT,
                    slot[0],
                    slot[1], slot[2], slot[3], slot[4]
            ));
        }
    }

    public static void showCustomizeDialog(Context ctx, WalletCardComponent card) {
        if (ctx == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Кастомизация карточки Gram");
        b.setItems(new String[]{
                "🎨 Цвет и градиент карточки",
                "✨ Стикеры на карточку (до 4)",
                "↺ Сбросить оформление"
        }, (d, which) -> {
            if (which == 0) {
                showThemePicker(ctx, card);
            } else if (which == 1) {
                showStickerPicker(ctx, card);
            } else {
                SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                prefs.edit().remove(KEY_THEME).remove(KEY_STICKERS).apply();
                if (card != null) applySavedCardStyle(card);
                Toast.makeText(ctx, "Оформление карточки сброшено", Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton(org.telegram.messenger.LocaleController.getString(org.telegram.messenger.R.string.Close), null);
        b.show();
    }

    private static void showThemePicker(Context ctx, WalletCardComponent card) {
        int current = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_THEME, 0);
        String[] labels = new String[THEME_NAMES.length];
        for (int i = 0; i < THEME_NAMES.length; i++) {
            labels[i] = (i == current ? "✅ " : "") + THEME_NAMES[i];
        }
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Цвет карточки");
        b.setItems(labels, (dialog, which) -> {
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt(KEY_THEME, which).apply();
            if (card != null) applyCardStyle(card, which);
            Toast.makeText(ctx, "Цвет обновлён", Toast.LENGTH_SHORT).show();
        });
        b.show();
    }

    private static void showStickerPicker(Context ctx, WalletCardComponent card) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ArrayList<String> selected = loadStickers(prefs);
        String[] items = new String[STICKER_CATALOG.length + 1];
        for (int i = 0; i < STICKER_CATALOG.length; i++) {
            String key = STICKER_CATALOG[i];
            boolean on = selected.contains(key);
            items[i] = (on ? "✅ " : "⬜ ") + STICKER_LABELS[i];
        }
        items[STICKER_CATALOG.length] = "🗑 Убрать все стикеры";

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Стикеры на карточку (" + selected.size() + "/" + MAX_STICKERS + ")");
        b.setItems(items, (dialog, which) -> {
            if (which == STICKER_CATALOG.length) {
                selected.clear();
                saveStickers(ctx, selected);
                if (card != null) applySavedStickers(card, prefs);
                Toast.makeText(ctx, "Стикеры убраны", Toast.LENGTH_SHORT).show();
                return;
            }
            String key = STICKER_CATALOG[which];
            if (selected.contains(key)) {
                selected.remove(key);
            } else {
                if (selected.size() >= MAX_STICKERS) {
                    selected.remove(0);
                }
                selected.add(key);
            }
            saveStickers(ctx, selected);
            if (card != null) applySavedStickers(card, prefs);
            showStickerPicker(ctx, card);
        });
        b.setPositiveButton("Готово", null);
        b.show();
    }
}
