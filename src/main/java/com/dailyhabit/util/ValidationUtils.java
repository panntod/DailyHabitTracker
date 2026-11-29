package com.dailyhabit.util;

public final class ValidationUtils {
    private ValidationUtils() {}

    public static String requireNotBlank(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " tidak boleh kosong");
        return value.trim();
    }

    public static int requirePositive(int value, String field) {
        if (value <= 0)
            throw new IllegalArgumentException(field + " harus lebih dari 0");
        return value;
    }

    public static String requireLength(String value, int min, int max, String field) {
        String v = requireNotBlank(value, field);
        if (v.length() < min || v.length() > max)
            throw new IllegalArgumentException(field + " harus " + min + "-" + max + " karakter");
        return v;
    }

    public static String requireUsername(String value) {
        String v = requireLength(value, 4, 20, "Username");
        if (!v.matches("[A-Za-z0-9_]+"))
            throw new IllegalArgumentException("Username hanya boleh huruf, angka, dan underscore");
        return v;
    }
}
