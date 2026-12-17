package com.circulink.util;

import com.circulink.exception.InvalidRequestException;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static void validatePasswordStrength(String password) {
        if (password == null || password.length() < 6) {
            throw new InvalidRequestException("Password must be at least 6 characters long.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        if (!hasLetter || !hasDigit) {
            throw new InvalidRequestException("Password must contain at least one letter and one digit.");
        }
    }

    public static void validatePhone(String phone) {
        if (phone == null || !phone.trim().matches("^\\d{10}$")) {
            throw new InvalidRequestException("Phone number must be exactly 10 digits.");
        }
    }

    public static String sanitizeCsvField(String raw) {
        if (raw == null) {
            return "";
        }
        String escaped = raw.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
