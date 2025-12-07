package com.rabin.rabinapp.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {
    private static final Locale locale = new Locale("id", "ID");
    private static final NumberFormat formatter = NumberFormat.getCurrencyInstance(locale);

    public static String format(double amount) {
        return formatter.format(amount);
    }

    public static String formatWithoutSymbol(double amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(locale);
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }
}

