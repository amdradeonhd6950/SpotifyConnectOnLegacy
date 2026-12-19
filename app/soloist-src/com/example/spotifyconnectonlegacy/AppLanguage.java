package com.example.spotifyconnectonlegacy;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

final class AppLanguage {
    private static final String PREFERENCE_LANGUAGE = "app_language";
    private static final String[] TAGS = {"", "ko", "en", "ja", "zh-CN", "zh-TW", "es"};
    private static final String[] NAMES = {"", "한국어", "English", "日本語", "简体中文", "繁體中文", "Español"};

    private AppLanguage() {}

    static String[] choices(Resources resources) {
        String[] choices = NAMES.clone();
        choices[0] = resources.getString(R.string.system_language);
        return choices;
    }

    static int selection(Context context) {
        String tag = preferences(context).getString(PREFERENCE_LANGUAGE, "");
        for (int index = 1; index < TAGS.length; index++) {
            if (TAGS[index].equals(tag)) return index;
        }
        return 0;
    }

    static void select(Context context, int index) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (index == 0) editor.remove(PREFERENCE_LANGUAGE);
        else editor.putString(PREFERENCE_LANGUAGE, TAGS[index]);
        LegacyPreferences.apply(editor);
    }

    static Resources resources(Context context) {
        Resources original = context.getResources();
        Configuration configuration = new Configuration(original.getConfiguration());
        int selected = selection(context);
        Locale locale = selected == 0 ? systemLocale() : localeForTag(TAGS[selected]);
        if (Build.VERSION.SDK_INT >= 17) {
            return Api17.resources(context, configuration, locale);
        }
        // Android 4.0–4.1 have no configuration context. Apply the app locale to its resources.
        if (!locale.equals(configuration.locale)) {
            configuration.locale = locale;
            original.updateConfiguration(configuration, original.getDisplayMetrics());
        }
        return original;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(SpotifyConnectService.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private static Locale systemLocale() {
        Configuration system = Resources.getSystem().getConfiguration();
        if (Build.VERSION.SDK_INT >= 24) return Api24.firstSupportedLocale(system);
        Locale supported = supportedLocale(system.locale);
        return supported == null ? Locale.ENGLISH : supported;
    }

    private static Locale supportedLocale(Locale locale) {
        if (locale == null) return null;
        switch (locale.getLanguage()) {
            case "ko": return Locale.KOREAN;
            case "en": return Locale.ENGLISH;
            case "ja": return Locale.JAPANESE;
            case "es": return new Locale("es");
            case "zh":
                if (Build.VERSION.SDK_INT >= 21) {
                    String script = Api21.script(locale);
                    if ("Hant".equals(script)) return Locale.TRADITIONAL_CHINESE;
                    if ("Hans".equals(script)) return Locale.SIMPLIFIED_CHINESE;
                }
                String country = locale.getCountry();
                return "TW".equals(country) || "HK".equals(country) || "MO".equals(country)
                        ? Locale.TRADITIONAL_CHINESE : Locale.SIMPLIFIED_CHINESE;
            default: return null;
        }
    }

    private static Locale localeForTag(String tag) {
        if ("zh-CN".equals(tag)) return Locale.SIMPLIFIED_CHINESE;
        if ("zh-TW".equals(tag)) return Locale.TRADITIONAL_CHINESE;
        return new Locale(tag);
    }

    @TargetApi(17)
    private static final class Api17 {
        static Resources resources(Context context, Configuration configuration, Locale locale) {
            configuration.setLocale(locale);
            return context.createConfigurationContext(configuration).getResources();
        }
    }

    @TargetApi(21)
    private static final class Api21 {
        static String script(Locale locale) {
            return locale.getScript();
        }
    }

    @TargetApi(24)
    private static final class Api24 {
        static Locale firstSupportedLocale(Configuration configuration) {
            LocaleList locales = configuration.getLocales();
            for (int index = 0; index < locales.size(); index++) {
                Locale supported = supportedLocale(locales.get(index));
                if (supported != null) return supported;
            }
            return Locale.ENGLISH;
        }
    }
}
