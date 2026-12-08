package com.dailyhabit.util;

import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern TIME_PATTERN = Pattern.compile("^([01]?\\d|2[0-3])[:.]([0-5]\\d)$");

    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static void requireNotBlank(String value, String fieldName) {
        if (isBlank(value)) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong.");
        }
    }

    public static void requireMinLength(String value, int minLength, String fieldName) {
        if (value == null || value.trim().length() < minLength) {
            throw new IllegalArgumentException(fieldName + " minimal harus " + minLength + " karakter.");
        }
    }

    public static void requirePositive(int number, String fieldName) {
        if (number <= 0) {
            throw new IllegalArgumentException(fieldName + " harus berupa angka lebih besar dari 0.");
        }
    }

        /** Memeriksa apakah teks berformat jam:menit 24 jam yang valid (07:30 atau 07.30). */
    public static boolean isValidTime(String value) {
        return value != null && TIME_PATTERN.matcher(value.trim()).matches();
    }

    /** Mengubah teks jam yang valid menjadi format baku "HH:mm"; melempar exception bila tidak valid. */
    public static String normalizeTime(String value) {
        if (!isValidTime(value)) {
            throw new IllegalArgumentException("Format waktu '" + (value == null ? "" : value.trim())
                    + "' tidak valid. Gunakan format jam:menit 24 jam, contoh 07:30.");
        }
        java.util.regex.Matcher m = TIME_PATTERN.matcher(value.trim());
        m.matches();
        return String.format("%02d:%s", Integer.parseInt(m.group(1)), m.group(2));
    }
}
