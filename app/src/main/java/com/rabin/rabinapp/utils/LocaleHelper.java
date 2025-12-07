package com.rabin.rabinapp.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.util.Log;
import java.util.Locale;

public class LocaleHelper {
    private static final String PREFS_NAME = "RABinSession";
    private static final String KEY_LANGUAGE = "language";
    private static final String DEFAULT_LANGUAGE = "id";

    /**
     * Set locale untuk aplikasi
     * @param context Context aplikasi
     * @param language Kode bahasa ("id" atau "en")
     * @return Context yang sudah di-update dengan locale baru
     */
    public static Context setLocale(Context context, String language) {
        Log.d("LocaleHelper", "setLocale called with: " + language);
        persistLanguage(context, language);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateContextResources(context, language);
        }
        
        return updateContextResourcesLegacy(context, language);
    }

    /**
     * Mendapatkan bahasa yang tersimpan
     * @param context Context aplikasi
     * @return Kode bahasa ("id" atau "en")
     */
    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE);
    }

    /**
     * Convert internal language code to Android locale code
     * "id" -> "in" (Indonesian), "en" -> "en" (English)
     */
    private static String getLocaleCode(String language) {
        if ("id".equals(language)) {
            return "in"; // Indonesian locale code
        }
        return language; // "en" or other
    }

    /**
     * Update context resources dengan locale baru (API 24+)
     */
    private static Context updateContextResources(Context context, String language) {
        String localeCode = getLocaleCode(language);
        Locale locale = new Locale(localeCode);
        Locale.setDefault(locale);
        
        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        
        return context.createConfigurationContext(configuration);
    }

    /**
     * Update context resources dengan locale baru (API < 24)
     */
    @SuppressWarnings("deprecation")
    private static Context updateContextResourcesLegacy(Context context, String language) {
        String localeCode = getLocaleCode(language);
        Locale locale = new Locale(localeCode);
        Locale.setDefault(locale);
        
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.locale = locale;
        
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        
        return context;
    }

    /**
     * Simpan bahasa ke SharedPreferences
     */
    private static void persistLanguage(Context context, String language) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_LANGUAGE, language);
        boolean saved = editor.commit(); // Use commit() instead of apply() to ensure it's saved immediately
        Log.d("LocaleHelper", "Language saved: " + language + ", success: " + saved);
    }

    /**
     * Update context resources untuk activity yang sudah ada
     * Digunakan di attachBaseContext atau onCreate
     */
    public static Context updateContextResources(Context context) {
        String language = getLanguage(context);
        Log.d("LocaleHelper", "updateContextResources - Language: " + language);
        String localeCode = getLocaleCode(language);
        Log.d("LocaleHelper", "updateContextResources - Locale code: " + localeCode);
        
        Locale locale = new Locale(localeCode);
        Locale.setDefault(locale);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Configuration configuration = context.getResources().getConfiguration();
            configuration.setLocale(locale);
            return context.createConfigurationContext(configuration);
        } else {
            @SuppressWarnings("deprecation")
            Resources resources = context.getResources();
            Configuration configuration = resources.getConfiguration();
            configuration.locale = locale;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
            return context;
        }
    }
}

