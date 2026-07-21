package com.rabin.rabinapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.LocaleList;
import android.util.Log;

import java.util.Locale;

public class LocaleHelper {
    private static final String PREFS_NAME = "RABinSession";
    private static final String KEY_LANGUAGE = "language";

    public static void setLocale(Context context, String language) {
        if (language == null || language.isEmpty()) {
            language = "id";
        }

        // Normalisasi: kalau masih ada "in" jadikan "id"
        if ("in".equals(language)) {
            language = "id";
        }

        Log.e("LOCALE", "setLocale: " + language);

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, language).apply();
    }

    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lang = prefs.getString(KEY_LANGUAGE, "id");

        if ("in".equals(lang)) {
            lang = "id";
        }

        Log.e("LOCALE", "getLanguage: " + lang);
        return lang;
    }

    public static Context updateContextResources(Context context) {
        // ⚠ Untuk Android 13+ jangan override manual lagi,
        // biarkan LocaleManager yang atur.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context;
        }

        String language = getLanguage(context);
        Log.e("LOCALE", "updateContextResources: " + language);

        Locale locale = new Locale(language);
        Locale.setDefault(locale);

        Configuration configuration =
                new Configuration(context.getResources().getConfiguration());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            LocaleList localeList = new LocaleList(locale);
            LocaleList.setDefault(localeList);
            configuration.setLocales(localeList);
        } else {
            configuration.setLocale(locale);
        }

        return context.createConfigurationContext(configuration);
    }
}
