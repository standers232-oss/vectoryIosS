package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Stars.StarsController;

public final class PrivateGramPlugins {

    private static final String PREFS = "pg_plugins_prefs";
    private static final String KEY_PLUGINS = "plugins_json";
    private static final String KEY_SNOW = "snow_enabled";
    private static final String KEY_SEEDED = "pypy_seeded";
    private static final long BEAR_GIFT_ID = 9000000000000017L;

    private PrivateGramPlugins() {}

    public static boolean isSnowEnabled() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return true;
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SNOW, true);
    }

    public static void setSnowEnabled(Context ctx, boolean enabled) {
        if (ctx == null) ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SNOW, enabled).apply();
        PrivateGramSnowView.refreshGlobal();
    }

    public static JSONArray getPlugins(Context ctx) {
        if (ctx == null) ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return new JSONArray();
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_PLUGINS, "[]");
        JSONArray arr;
        try {
            arr = new JSONArray(raw);
        } catch (Exception e) {
            arr = new JSONArray();
        }
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            try {
                JSONObject pypy = new JSONObject();
                pypy.put("id", "pypy_bears");
                pypy.put("name", ".pypy -> 5 мишек (ТЕСТ)");
                pypy.put("author", "@vederl");
                pypy.put("version", "1.0");
                pypy.put("enabled", true);
                pypy.put("command", ".pypy");
                pypy.put("action", "send_gift");
                pypy.put("dm_only", true);
                pypy.put("gift_id", BEAR_GIFT_ID);
                pypy.put("count", 5);
                pypy.put("caption", "ТЕСТ");
                arr.put(pypy);
                prefs.edit()
                        .putString(KEY_PLUGINS, arr.toString())
                        .putBoolean(KEY_SEEDED, true)
                        .apply();
            } catch (Exception ignored) {}
        }
        return arr;
    }

    public static void savePlugins(Context ctx, JSONArray arr) {
        if (ctx == null) ctx = ApplicationLoader.applicationContext;
        if (ctx == null || arr == null) return;
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_PLUGINS, arr.toString())
                .apply();
    }

    public static void applyPluginEffects(Context ctx, JSONObject obj) {
        if (ctx == null || obj == null) return;
        if (obj.has("snow_enabled")) {
            setSnowEnabled(ctx, obj.optBoolean("snow_enabled", true));
        }
        if (obj.has("card_theme")) {
            ctx.getSharedPreferences("gram_card_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("card_theme", obj.optInt("card_theme", 0))
                    .apply();
        }
    }

    public static boolean handleOutgoingCommand(int account, long dialogId, String text) {
        if (TextUtils.isEmpty(text)) return false;
        String cmd = text.trim();
        if (!cmd.startsWith(".")) return false;
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) return false;
        JSONArray arr = getPlugins(ctx);
        for (int i = 0; i < arr.length(); i++) {
            JSONObject p = arr.optJSONObject(i);
            if (p == null || !p.optBoolean("enabled", true)) continue;
            String pCmd = p.optString("command", "").trim();
            if (pCmd.isEmpty() || !cmd.equalsIgnoreCase(pCmd)) continue;
            boolean dmOnly = p.optBoolean("dm_only", true);
            if (dmOnly && dialogId <= 0) {
                AndroidUtilities.runOnUIThread(() ->
                        Toast.makeText(ctx, "Команда " + pCmd + " работает только в ЛС", Toast.LENGTH_SHORT).show());
                return true;
            }
            String action = p.optString("action", "send_gift");
            if ("send_gift".equalsIgnoreCase(action)) {
                long giftId = p.optLong("gift_id", BEAR_GIFT_ID);
                int count = Math.max(1, Math.min(20, p.optInt("count", 5)));
                String caption = p.optString("caption", "ТЕСТ");
                sendGiftBatch(account, dialogId, giftId, count, caption);
                return true;
            } else if ("send_text".equalsIgnoreCase(action)) {
                String msg = p.optString("message_text", "");
                if (!msg.isEmpty()) {
                    SendMessagesHelper.getInstance(account).sendMessage(
                            SendMessagesHelper.SendMessageParams.of(msg, dialogId));
                }
                return true;
            } else if ("toast".equalsIgnoreCase(action)) {
                String msg = p.optString("message_text", p.optString("name", "Plugin executed"));
                AndroidUtilities.runOnUIThread(() -> Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
                return true;
            }
        }
        return false;
    }

    private static void sendGiftBatch(int account, long dialogId, long giftId, int count, String caption) {
        Context ctx = ApplicationLoader.applicationContext;
        StarsController stars = StarsController.getInstance(account);
        TL_stars.StarGift resolved = stars.getStarGift(giftId);
        if (resolved == null) {
            resolved = new TL_stars.TL_starGift();
            resolved.id = giftId;
        }
        final TL_stars.StarGift gift = resolved;
        final TLRPC.TL_textWithEntities msgText;
        if (!TextUtils.isEmpty(caption)) {
            msgText = new TLRPC.TL_textWithEntities();
            msgText.text = caption;
        } else {
            msgText = null;
        }
        for (int i = 0; i < count; i++) {
            final int idx = i;
            AndroidUtilities.runOnUIThread(() -> {
                stars.buyStarGift(gift, false, false, dialogId, msgText, (ok, err) -> {
                    if (idx == count - 1 && ctx != null) {
                        Toast.makeText(ctx, ok ? ("Отправлено подарков: " + count) : ("Ошибка: " + err), Toast.LENGTH_SHORT).show();
                    }
                });
            }, i * 250L);
        }
    }

    public static void showPluginManager(Context ctx) {
        if (ctx == null) return;
        JSONArray arr = getPlugins(ctx);
        String[] labels = new String[arr.length() + 1];
        for (int i = 0; i < arr.length(); i++) {
            JSONObject p = arr.optJSONObject(i);
            String name = p != null ? p.optString("name", "Plugin") : "Plugin";
            boolean on = p == null || p.optBoolean("enabled", true);
            labels[i] = (on ? "✅ " : "⛔ ") + name;
        }
        labels[arr.length()] = "➕ Добавить плагин (.pgplug JSON)";

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Плагины PrivateGram (.pgplug)");
        b.setItems(labels, (d, which) -> {
            if (which == arr.length()) {
                showAddPluginDialog(ctx);
                return;
            }
            JSONObject p = arr.optJSONObject(which);
            if (p != null) {
                boolean next = !p.optBoolean("enabled", true);
                try {
                    p.put("enabled", next);
                    if (next) applyPluginEffects(ctx, p);
                    savePlugins(ctx, arr);
                    Toast.makeText(ctx, (next ? "Включён: " : "Выключен: ") + p.optString("name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            }
            showPluginManager(ctx);
        });
        b.setNegativeButton("Закрыть", null);
        b.show();
    }

    public static void showAddPluginDialog(Context ctx) {
        if (ctx == null) return;
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(16);
        box.setPadding(pad, pad / 2, pad, 0);

        EditText input = new EditText(ctx);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(5);
        input.setText("{\"id\":\"custom_cmd\",\"name\":\"Мой плагин\",\"command\":\".hi\",\"action\":\"send_text\",\"dm_only\":false,\"message_text\":\"Привет из PrivateGram!\",\"enabled\":true}");
        box.addView(input);

        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle("Установка .pgplug");
        b.setView(box);
        b.setPositiveButton("Установить", (d, w) -> {
            try {
                JSONObject obj = new JSONObject(input.getText().toString().trim());
                if (!obj.has("enabled")) obj.put("enabled", true);
                if (!obj.has("name")) obj.put("name", obj.optString("command", "Custom .pgplug"));
                JSONArray arr = getPlugins(ctx);
                arr.put(obj);
                savePlugins(ctx, arr);
                applyPluginEffects(ctx, obj);
                Toast.makeText(ctx, "Плагин добавлен!", Toast.LENGTH_SHORT).show();
                showPluginManager(ctx);
            } catch (Exception e) {
                Toast.makeText(ctx, "Неверный JSON .pgplug", Toast.LENGTH_SHORT).show();
            }
        });
        b.setNegativeButton("Отмена", null);
        b.show();
    }
}
