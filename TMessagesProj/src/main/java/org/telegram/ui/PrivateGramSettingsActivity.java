package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.Toast;

import org.telegram.margelet.MargyYou;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.MenuDrawable;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.Wallet.PrivateGramWalletHelper;

import java.util.ArrayList;

public class PrivateGramSettingsActivity extends UniversalFragment {

    private static final String PREFS_UI = "privategram_ui_prefs";
    private static final String KEY_UI_MODE = "ui_mode";
    public static final int UI_MODE_M3 = 0;
    public static final int UI_MODE_REGULAR = 1;
    public static final int UI_MODE_OLD = 2;

    private static final int ID_PLUGINS = 1;
    private static final int ID_SNOW = 2;
    private static final int ID_ICONS = 3;
    private static final int ID_CARD_STYLE = 4;
    private static final int ID_PROFILE_COLOR = 7;
    private static final int ID_UI_STYLE = 8;
    private static final int ID_MUSIC_PLAYER = 9;
    private static final int ID_SUPPORT = 5;
    private static final int ID_CHANNEL = 6;

    private UniversalAdapter lastAdapter;

    public static int getUiMode() {
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx == null) {
            return MargyYou.on() ? UI_MODE_M3 : UI_MODE_REGULAR;
        }
        int saved = ctx.getSharedPreferences(PREFS_UI, Context.MODE_PRIVATE).getInt(KEY_UI_MODE, -1);
        if (saved >= UI_MODE_M3 && saved <= UI_MODE_OLD) {
            return saved;
        }
        return MargyYou.on() ? UI_MODE_M3 : UI_MODE_REGULAR;
    }

    public static void setUiMode(int mode) {
        if (mode < UI_MODE_M3 || mode > UI_MODE_OLD) {
            mode = UI_MODE_M3;
        }
        Context ctx = ApplicationLoader.applicationContext;
        if (ctx != null) {
            ctx.getSharedPreferences(PREFS_UI, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_UI_MODE, mode)
                    .apply();
        }
        MargyYou.setEnabled(mode == UI_MODE_M3);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.reloadInterface);
    }

    public static boolean isOldTelegramUi() {
        return getUiMode() == UI_MODE_OLD;
    }

    private static String uiModeTitle(int mode) {
        if (mode == UI_MODE_REGULAR) return "Обычный Telegram";
        if (mode == UI_MODE_OLD) return "Старый Telegram";
        return "M3 Expressive";
    }

    @Override
    protected CharSequence getTitle() {
        return "PrivateGram";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        lastAdapter = adapter;
        items.add(UItem.asHeader("Плагины и интерфейс"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PLUGINS, 0xFFF09F1B, 0xFFE18A11, R.drawable.settings_features, "Плагины (.plugin)", "Установить и управлять"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_UI_STYLE, 0xFF7E57C2, 0xFF5E35B1, R.drawable.margy_ic_palette, "Стиль интерфейса", uiModeTitle(getUiMode())));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_MUSIC_PLAYER, 0xFF009688, 0xFF00796B, R.drawable.margy_ic_library_music, "Музыкальный плеер", "Локальная музыка, плейлисты и текст"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_SNOW, 0xFF3095F5, 0xFF1D7CE0, R.drawable.settings_chat, "Снежинки в интерфейсе", PrivateGramPlugins.isSnowEnabled() ? "Вкл" : "Выкл"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_ICONS, 0xFF55CA47, 0xFF27B434, R.drawable.settings_account, "Иконка приложения", "AyuGram / PrivateGram"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CARD_STYLE, 0xFF75A5E8, 0xFF5887CE, R.drawable.settings_gram_24, "Стиль карточки Gram", "Цвет и стикеры из наборов"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_PROFILE_COLOR, 0xFFE95C8F, 0xFFC43B74, R.drawable.settings_account, "Кастомизация профиля", "Цвет, фон, статус"));

        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("PrivateGram"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_SUPPORT, 0xFF1EA362, 0xFF0B8548, R.drawable.settings_ask, "Поддержка", "@vederl"));
        items.add(SettingsActivity.SettingCell.Factory.of(ID_CHANNEL, 0xFF3095F5, 0xFF1D7CE0, R.drawable.settings_channel, "Telegram канал", "@privategram_officiall"));
        items.add(UItem.asShadow("PrivateGram v1.2.1 — плагины (.pgplug), плеер и кастомизация"));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item == null) return;
        Activity act = getParentActivity();
        switch (item.id) {
            case ID_PLUGINS:
                presentFragment(new MargeletPluginsActivity());
                break;
            case ID_UI_STYLE:
                if (act != null) showUiModePicker(act);
                break;
            case ID_MUSIC_PLAYER:
                presentFragment(new MargyMusicActivity());
                break;
            case ID_SNOW:
                if (act != null) {
                    boolean next = !PrivateGramPlugins.isSnowEnabled();
                    PrivateGramPlugins.setSnowEnabled(act, next);
                    Toast.makeText(act, next ? "Снежинки включены" : "Снежинки выключены", Toast.LENGTH_SHORT).show();
                    if (lastAdapter != null) lastAdapter.update(true);
                }
                break;
            case ID_ICONS:
                if (act != null) showIconPicker(act);
                break;
            case ID_CARD_STYLE:
                if (act != null) PrivateGramWalletHelper.showCustomizeDialog(act, null);
                break;
            case ID_PROFILE_COLOR:
                presentFragment(new PeerColorActivity(0).startOnProfile());
                break;
            case ID_SUPPORT:
                getMessagesController().openByUserName("vederl", this, 0);
                break;
            case ID_CHANNEL:
                getMessagesController().openByUserName("privategram_officiall", this, 0);
                break;
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    private void showUiModePicker(Activity act) {
        int cur = getUiMode();
        String[] options = new String[]{
                (cur == UI_MODE_M3 ? "[Активен] " : "") + "M3 Expressive (Material You)",
                (cur == UI_MODE_REGULAR ? "[Активен] " : "") + "Обычный Telegram (нижние вкладки)",
                (cur == UI_MODE_OLD ? "[Активен] " : "") + "Старый Telegram (без нижней панели)"
        };
        AlertDialog.Builder b = new AlertDialog.Builder(act);
        b.setTitle("Стиль интерфейса");
        b.setItems(options, (d, which) -> {
            setUiMode(which);
            Toast.makeText(act, "Режим: " + uiModeTitle(which), Toast.LENGTH_SHORT).show();
            if (lastAdapter != null) lastAdapter.update(true);
        });
        b.setNegativeButton(LocaleController.getString(R.string.Close), null);
        b.show();
    }

    private void showIconPicker(Activity act) {
        LauncherIconController.LauncherIcon[] icons = LauncherIconController.LauncherIcon.values();
        String[] titles = new String[icons.length];
        for (int i = 0; i < icons.length; i++) {
            String title = LocaleController.getString(icons[i].title);
            if (LauncherIconController.isEnabled(icons[i])) {
                title = "[Активна] " + title;
            }
            titles[i] = title;
        }
        AlertDialog.Builder b = new AlertDialog.Builder(act);
        b.setTitle("Выбор иконки приложения");
        b.setItems(titles, (d, which) -> {
            LauncherIconController.setIcon(icons[which]);
            Toast.makeText(act, "Иконка изменена!", Toast.LENGTH_SHORT).show();
        });
        b.show();
    }
}
