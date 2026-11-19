package com.promo.finance.infra.validation;

import com.promo.finance.core.exception.ValidationException;

public final class InputValidator {
    private InputValidator() {}

    public static double parseAmount(String raw) {
        try {
            double v = Double.parseDouble(raw.trim());
            if (v <= 0) throw new ValidationException("Сумма должна быть больше 0");
            return v;
        } catch (NumberFormatException e) {
            throw new ValidationException("Некорректный формат числа: " + raw);
        }
    }

    public static String requireNonEmpty(String value, String field) {
        if (value == null || value.isBlank())
            throw new ValidationException("Поле «" + field + "» не может быть пустым");
        return value.trim();
    }
}