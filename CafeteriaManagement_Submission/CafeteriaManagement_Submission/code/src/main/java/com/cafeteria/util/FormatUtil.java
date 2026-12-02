package com.cafeteria.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FormatUtil {

    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final NumberFormat NUMBER_FMT =
            NumberFormat.getNumberInstance(Locale.US);

    private FormatUtil() {
    }

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) {
            return "0 VND";
        }
        return NUMBER_FMT.format(amount.longValue()) + " VND";
    }

    public static String formatDateTime(LocalDateTime dt) {
        if (dt == null) {
            return "-";
        }
        return dt.format(DATE_TIME_FMT);
    }

    public static String truncate(String text, int maxLen) {
        if (text == null) {
            return "-";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }

    public static void printLine(int length) {
        System.out.println("=".repeat(length));
    }

    public static void printDashLine(int length) {
        System.out.println("-".repeat(length));
    }
}
