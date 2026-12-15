package org.telegram.margelet;

import android.content.Context;
import android.content.SharedPreferences;

import org.telegram.messenger.ApplicationLoader;

public class MargeletConfig {

    private static final String PREFS = "margelet";

    public static final int INPUT_LINES_DEFAULT = 6;
    public static final float INPUT_TEXT_SIZE_DEFAULT = 18f;

    public static final String APP_NAME = "PrivateGram";
    public static final String APP_VERSION = "2.0";

    public static final String CHANNEL_URL = "https://t.me/privategram_officiall";
    public static final String SOURCE_URL = "https://privategram.duckdns.org";

    public static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String pluginsDocsUrl() {
        return "https://privategram.duckdns.org";
    }

    public static boolean pluginsEnabled() {
        return prefs().getBoolean("plugins_enabled", true);
    }

    public static void setPluginsEnabled(boolean enabled) {
        prefs().edit().putBoolean("plugins_enabled", enabled).apply();
    }

    public static boolean pluginEnabled(String id) {
        if (id == null) return false;
        return prefs().getBoolean("plugin_enabled_" + id, false);
    }

    public static void setPluginEnabled(String id, boolean enabled) {
        if (id == null) return;
        prefs().edit().putBoolean("plugin_enabled_" + id, enabled).apply();
    }

    public static boolean claimExamplePlugin() {
        SharedPreferences p = prefs();
        if (p.getBoolean("example_plugin_claimed", false)) {
            return false;
        }
        p.edit().putBoolean("example_plugin_claimed", true).apply();
        return true;
    }

    public static boolean anyScreenshots() {
        return false;
    }

    public static int inputMaxLines() {
        return INPUT_LINES_DEFAULT;
    }

    public static float inputTextSize() {
        return INPUT_TEXT_SIZE_DEFAULT;
    }

    public static boolean freeEmoji() {
        return true;
    }
}
