package com.auca.interfaces;

import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Contract for self-validating, self-describing records.
 * The static helpers below are shared field validators (no object needed).
 */
public interface Validatable {

    /** Interface constant (public static final): maximum allowed money value. */
    BigDecimal MAX_MONEY = new BigDecimal("999999999999.99");

    void validate() throws ValidationException;
    void printDetails();
    String getSummary();

    // ------------------------------------------------------------------ helpers
    static String text(String label, String v, int min, int max) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required (blank is not allowed).");
        String t = v.trim();
        if (t.length() < min || t.length() > max)
            throw new ValidationException(label + " must be " + min + "-" + max + " characters (you entered " + t.length() + ").");
        return t;
    }

    static String digits(String label, String v, int len) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required.");
        String t = v.trim();
        if (!t.matches("\\d{" + len + "}")) throw new ValidationException(label + " must be exactly " + len + " digits.");
        return t;
    }

    static String code(String label, String v, int min, int max) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required.");
        String t = v.trim();
        if (!t.matches("[A-Z0-9-]{" + min + "," + max + "}"))
            throw new ValidationException(label + " must be " + min + "-" + max + " UPPERCASE letters, digits or hyphens.");
        return t;
    }

    static String email(String v) throws ValidationException {
        String t = text("Email", v, 5, 120);
        if (!t.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}") || t.contains("..") || t.startsWith("."))
            throw new ValidationException("Email is not syntactically valid (example: name@example.com).");
        return t;
    }

    static String phone(String v) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException("Phone number is required.");
        String t = v.trim();
        if (!t.matches("\\+?\\d{10,15}")) throw new ValidationException("Phone must be 10-15 digits with an optional leading +.");
        return t;
    }

    /** Strict YYYY-MM-DD parsing; impossible dates such as 2025-02-30 are rejected. */
    static LocalDate date(String label, String v) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required (format YYYY-MM-DD).");
        String t = v.trim();
        if (!t.matches("\\d{4}-\\d{2}-\\d{2}")) throw new ValidationException(label + " must use the strict format YYYY-MM-DD.");
        try {
            return LocalDate.parse(t);
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " is not a real calendar date: " + t);
        }
    }

    static LocalDate pastDate(String label, String v) throws ValidationException {
        LocalDate d = date(label, v);
        if (d.isAfter(LocalDate.now())) throw new ValidationException(label + " cannot be in the future.");
        return d;
    }

    static BigDecimal money(String label, String v, boolean allowNegative) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required.");
        String t = v.trim();
        BigDecimal b;
        try {
            b = new BigDecimal(t);
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " is not a valid number: '" + t + "'.");
        }
        if (t.toLowerCase().contains("e")) throw new ValidationException(label + " must be written in plain decimal form.");
        moneyRange(label, b, allowNegative);
        return b.setScale(2);
    }

    static void moneyRange(String label, BigDecimal b, boolean allowNegative) throws ValidationException {
        if (b == null) throw new ValidationException(label + " is required.");
        if (b.signum() < 0 && !allowNegative) throw new ValidationException(label + " cannot be negative.");
        if (b.stripTrailingZeros().scale() > 2) throw new ValidationException(label + " allows at most 2 decimal places.");
        if (b.abs().compareTo(MAX_MONEY) > 0) throw new ValidationException(label + " is too large (maximum 999999999999.99).");
    }

    static BigDecimal rate(String label, String v) throws ValidationException {
        BigDecimal r = money(label, v, true);
        if (r.signum() < 0 || r.compareTo(new BigDecimal("100")) > 0) throw new ValidationException(label + " must be between 0 and 100 inclusive.");
        return r;
    }

    static String oneOf(String label, String v, String... options) throws ValidationException {
        if (v == null || v.trim().isEmpty()) throw new ValidationException(label + " is required.");
        String t = v.trim().toUpperCase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(t)) return t;
            sb.append(i == 0 ? "" : " / ").append(options[i]);
        }
        throw new ValidationException(label + " must be one of: " + sb + ".");
    }

    static String yesNo(String label, String v) throws ValidationException {
        String t = v == null ? "" : v.trim().toUpperCase();
        if (t.equals("Y")) t = "YES";
        if (t.equals("N")) t = "NO";
        return oneOf(label, t, "YES", "NO");
    }
}
