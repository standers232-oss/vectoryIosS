package org.telegram.ui.Wallet;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.DocumentObject;
import org.telegram.messenger.ImageLocation;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.R;
import org.telegram.messenger.SvgHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BackupImageView;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PrivateGramWalletHelper {

    private static final String PREFS = "gram_card_prefs";
    private static final String KEY_THEME = "card_theme";
    private static final String KEY_STICKERS_V2 = "card_stickers_docs";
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

    private static final int[][] STICKER_SLOTS = new int[][]{
            // gravity, marginLeftDp, marginTopDp, marginRightDp, marginBottomDp, rotationDeg, sizeDp
            {Gravity.TOP | Gravity.RIGHT, 0, 14, 16, 0, 10, 44},
            {Gravity.BOTTOM | Gravity.RIGHT, 0, 0, 56, 12, -10, 40},
            {Gravity.TOP | Gravity.RIGHT, 0, 22, 64, 0, -14, 36},
            {Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12, 6, 38}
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

    private static final class StickerEntry {
        final long docId;
        final String encodedDoc;
        final TLRPC.Document document;

        StickerEntry(long docId, String encodedDoc, TLRPC.Document document) {
            this.docId = docId;
            this.encodedDoc = encodedDoc;
            this.document = document;
        }
    }

    private static String serializeDocument(TLRPC.Document doc) {
        if (doc == null) return null;
        SerializedData data = new SerializedData();
        try {
            doc.serializeToStream(data);
            return Base64.encodeToString(data.toByteArray(), Base64.NO_WRAP);
        } catch (Throwable ignored) {
            return null;
        } finally {
            data.cleanup();
        }
    }

    private static TLRPC.Document deserializeDocument(String b64) {
        if (TextUtils.isEmpty(b64)) return null;
        try {
            byte[] raw = Base64.decode(b64, Base64.DEFAULT);
            SerializedData data = new SerializedData(raw);
            try {
                int constructor = data.readInt32(false);
                return TLRPC.Document.TLdeserialize(data, constructor, false);
            } finally {
                data.cleanup();
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ArrayList<StickerEntry> loadStickerEntries(SharedPreferences prefs) {
        ArrayList<StickerEntry> list = new ArrayList<>();
        String raw = prefs.getString(KEY_STICKERS_V2, "");
        if (!TextUtils.isEmpty(raw)) {
            for (String part : raw.split(",")) {
                String trimmed = part.trim();
                int sep = trimmed.indexOf('|');
                if (sep <= 0) continue;
                try {
                    long id = Long.parseLong(trimmed.substring(0, sep));
                    String b64 = trimmed.substring(sep + 1);
                    TLRPC.Document doc = deserializeDocument(b64);
                    if (doc != null) {
                        list.add(new StickerEntry(id, b64, doc));
                        if (list.size() >= MAX_STICKERS) break;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return list;
    }

    private static void saveStickerEntries(Context ctx, List<StickerEntry> list) {
        ArrayList<String> parts = new ArrayList<>();
        for (StickerEntry e : list) {
            if (e != null && !TextUtils.isEmpty(e.encodedDoc)) {
                parts.add(e.docId + "|" + e.encodedDoc);
            }
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_STICKERS_V2, TextUtils.join(",", parts))
                .apply();
    }

    public static void applySavedStickers(WalletCardComponent card, SharedPreferences prefs) {
        if (card == null || prefs == null) return;
        FrameLayout layer = card.getPgStickersLayer();
        if (layer == null) return;
        layer.removeAllViews();
        ArrayList<StickerEntry> stickers = loadStickerEntries(prefs);
        for (int i = 0; i < stickers.size() && i < STICKER_SLOTS.length; i++) {
            TLRPC.Document doc = stickers.get(i).document;
            if (doc == null) continue;
            int[] slot = STICKER_SLOTS[i];
            BackupImageView imageView = new BackupImageView(card.getContext());
            imageView.setLayerNum(7);
            imageView.setAspectFit(true);
            imageView.getImageReceiver().setAllowStartLottieAnimation(true);
            SvgHelper.SvgDrawable svgThumb = DocumentObject.getSvgThumb(doc, Theme.key_windowBackgroundGray, 0.5f);
            imageView.setImage(ImageLocation.getForDocument(doc), "80_80", "webp", svgThumb, doc);
            imageView.setAlpha(0.95f);
            imageView.setRotation(slot[5]);
            int sizeDp = slot[6];
            layer.addView(imageView, LayoutHelper.createFrame(
                    sizeDp, sizeDp, slot[0], slot[1], slot[2], slot[3], slot[4]
            ));
        }
    }

    public static void showCustomizeDialog(Context ctx, WalletCardComponent card) {
        if (ctx == null) return;
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Кастомизация карточки Gram");
        b.setItems(new String[]{
                "Цвет и градиент карточки",
                "Стикеры из моих наборов (до 4)",
                "Сбросить оформление"
        }, (d, which) -> {
            if (which == 0) {
                showThemePicker(ctx, card);
            } else if (which == 1) {
                showStickerPicker(ctx, card);
            } else {
                SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                prefs.edit().remove(KEY_THEME).remove(KEY_STICKERS_V2).apply();
                if (card != null) applySavedCardStyle(card);
                Toast.makeText(ctx, "Оформление карточки сброшено", Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton(LocaleController.getString(R.string.Close), null);
        b.show();
    }

    private static void showThemePicker(Context ctx, WalletCardComponent card) {
        int current = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_THEME, 0);
        String[] labels = new String[THEME_NAMES.length];
        for (int i = 0; i < THEME_NAMES.length; i++) {
            labels[i] = (i == current ? "[Активен] " : "") + THEME_NAMES[i];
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

    private static Map<String, ArrayList<TLRPC.Document>> collectUserStickerPacks() {
        int acc = UserConfig.selectedAccount;
        MediaDataController mdc = MediaDataController.getInstance(acc);
        mdc.checkStickers(MediaDataController.TYPE_IMAGE);
        mdc.checkStickers(MediaDataController.TYPE_EMOJIPACKS);

        LinkedHashMap<String, ArrayList<TLRPC.Document>> packs = new LinkedHashMap<>();

        ArrayList<TLRPC.Document> recent = mdc.getRecentStickers(MediaDataController.TYPE_IMAGE);
        if (recent != null && !recent.isEmpty()) {
            packs.put("Недавние", new ArrayList<>(recent.subList(0, Math.min(20, recent.size()))));
        }

        ArrayList<TLRPC.TL_messages_stickerSet> sets = mdc.getStickerSets(MediaDataController.TYPE_IMAGE);
        if (sets != null) {
            for (TLRPC.TL_messages_stickerSet s : sets) {
                if (s == null || s.set == null || s.documents == null || s.documents.isEmpty()) continue;
                String title = TextUtils.isEmpty(s.set.title) ? "Набор" : s.set.title;
                packs.put(title, new ArrayList<>(s.documents));
            }
        }

        ArrayList<TLRPC.TL_messages_stickerSet> emojiSets = mdc.getStickerSets(MediaDataController.TYPE_EMOJIPACKS);
        if (emojiSets != null) {
            for (TLRPC.TL_messages_stickerSet s : emojiSets) {
                if (s == null || s.set == null || s.documents == null || s.documents.isEmpty()) continue;
                String title = (TextUtils.isEmpty(s.set.title) ? "Эмодзи-набор" : s.set.title);
                if (!packs.containsKey(title)) {
                    packs.put(title, new ArrayList<>(s.documents.subList(0, Math.min(24, s.documents.size()))));
                }
            }
        }
        return packs;
    }

    private static boolean containsDocId(List<StickerEntry> list, long id) {
        for (StickerEntry e : list) {
            if (e.docId == id) return true;
        }
        return false;
    }

    private static void removeDocId(List<StickerEntry> list, long id) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).docId == id) {
                list.remove(i);
            }
        }
    }

    private static void showStickerPicker(Context ctx, WalletCardComponent card) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        ArrayList<StickerEntry> selected = loadStickerEntries(prefs);
        Map<String, ArrayList<TLRPC.Document>> packs = collectUserStickerPacks();

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(10), dp(16), dp(8));

        TextView selectedTitle = new TextView(ctx);
        selectedTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        selectedTitle.setTypeface(AndroidUtilities.bold());
        selectedTitle.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
        root.addView(selectedTitle, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        LinearLayout selectedBar = new LinearLayout(ctx);
        selectedBar.setOrientation(LinearLayout.HORIZONTAL);
        selectedBar.setGravity(Gravity.CENTER_VERTICAL);
        selectedBar.setPadding(dp(8), dp(8), dp(8), dp(8));
        GradientDrawable barBg = new GradientDrawable();
        barBg.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
        barBg.setCornerRadius(dp(12));
        selectedBar.setBackground(barBg);
        root.addView(selectedBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, dp(64), 0, 0, 0, 10));

        HorizontalScrollView tabsScroll = new HorizontalScrollView(ctx);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tabsRow = new LinearLayout(ctx);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsScroll.addView(tabsRow, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
        root.addView(tabsScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        ScrollView gridScroll = new ScrollView(ctx);
        GridLayout grid = new GridLayout(ctx);
        grid.setColumnCount(4);
        gridScroll.addView(grid, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(gridScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, dp(260)));

        final Runnable[] refreshSelectedRef = new Runnable[1];
        refreshSelectedRef[0] = () -> {
            selectedTitle.setText("Выбранные стикеры (" + selected.size() + "/" + MAX_STICKERS + ") — нажмите для удаления");
            selectedBar.removeAllViews();
            if (selected.isEmpty()) {
                TextView empty = new TextView(ctx);
                empty.setText("Нажмите на любой стикер ниже");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                empty.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                empty.setGravity(Gravity.CENTER);
                selectedBar.addView(empty, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));
                return;
            }
            for (StickerEntry entry : new ArrayList<>(selected)) {
                BackupImageView iv = new BackupImageView(ctx);
                iv.setLayerNum(7);
                iv.setAspectFit(true);
                iv.setImage(ImageLocation.getForDocument(entry.document), "80_80", "webp", DocumentObject.getSvgThumb(entry.document, Theme.key_windowBackgroundGray, 0.5f), entry.document);
                iv.setPadding(dp(4), dp(4), dp(4), dp(4));
                iv.setOnClickListener(v -> {
                    removeDocId(selected, entry.docId);
                    saveStickerEntries(ctx, selected);
                    if (card != null) applySavedStickers(card, prefs);
                    refreshSelectedRef[0].run();
                });
                selectedBar.addView(iv, LayoutHelper.createLinear(48, 48, 0, 0, 6, 0));
            }
        };

        final String[] activePack = new String[]{packs.isEmpty() ? null : packs.keySet().iterator().next()};
        final Runnable[] renderGridRef = new Runnable[1];
        renderGridRef[0] = () -> {
            grid.removeAllViews();
            tabsRow.removeAllViews();
            if (packs.isEmpty()) {
                TextView empty = new TextView(ctx);
                empty.setText("У вас пока нет установленных стикерпаков. Откройте любой набор стикеров в PrivateGram и нажмите Добавить.");
                empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                empty.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
                empty.setPadding(dp(8), dp(18), dp(8), dp(18));
                grid.addView(empty);
                return;
            }
            for (String title : packs.keySet()) {
                boolean isSel = TextUtils.equals(title, activePack[0]);
                TextView tab = new TextView(ctx);
                tab.setText(title);
                tab.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                tab.setTypeface(AndroidUtilities.bold());
                tab.setPadding(dp(12), dp(6), dp(12), dp(6));
                tab.setTextColor(isSel ? Color.WHITE : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
                GradientDrawable pill = new GradientDrawable();
                pill.setCornerRadius(dp(14));
                pill.setColor(isSel ? Theme.getColor(Theme.key_featuredStickers_addButton) : Theme.getColor(Theme.key_windowBackgroundGray));
                tab.setBackground(pill);
                tab.setOnClickListener(v -> {
                    activePack[0] = title;
                    renderGridRef[0].run();
                });
                tabsRow.addView(tab, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 6, 0));
            }

            ArrayList<TLRPC.Document> docs = packs.get(activePack[0]);
            if (docs == null) return;
            for (TLRPC.Document doc : docs) {
                FrameLayout cell = new FrameLayout(ctx);
                boolean chosen = containsDocId(selected, doc.id);
                if (chosen) {
                    GradientDrawable hl = new GradientDrawable();
                    hl.setCornerRadius(dp(10));
                    hl.setColor(0x22248BDA);
                    hl.setStroke(dp(1.5f), Theme.getColor(Theme.key_featuredStickers_addButton));
                    cell.setBackground(hl);
                }
                BackupImageView iv = new BackupImageView(ctx);
                iv.setLayerNum(7);
                iv.setAspectFit(true);
                iv.setImage(ImageLocation.getForDocument(doc), "80_80", "webp", DocumentObject.getSvgThumb(doc, Theme.key_windowBackgroundGray, 0.5f), doc);
                cell.addView(iv, LayoutHelper.createFrame(58, 58, Gravity.CENTER));
                cell.setOnClickListener(v -> {
                    if (containsDocId(selected, doc.id)) {
                        removeDocId(selected, doc.id);
                    } else {
                        String enc = serializeDocument(doc);
                        if (enc != null) {
                            if (selected.size() >= MAX_STICKERS) {
                                selected.remove(0);
                            }
                            selected.add(new StickerEntry(doc.id, enc, doc));
                        }
                    }
                    saveStickerEntries(ctx, selected);
                    if (card != null) applySavedStickers(card, prefs);
                    refreshSelectedRef[0].run();
                    renderGridRef[0].run();
                });
                GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                lp.width = dp(70);
                lp.height = dp(70);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                grid.addView(cell, lp);
            }
        };

        refreshSelectedRef[0].run();
        renderGridRef[0].run();

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Стикеры на карточку Gram");
        b.setView(root);
        b.setNeutralButton("Убрать все", (d, w) -> {
            selected.clear();
            saveStickerEntries(ctx, selected);
            if (card != null) applySavedStickers(card, prefs);
            Toast.makeText(ctx, "Стикеры убраны", Toast.LENGTH_SHORT).show();
        });
        b.setPositiveButton("Готово", null);
        b.show();
    }
}
