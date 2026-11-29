package com.dailyhabit.util;

public class ValidationUtils {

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
}
