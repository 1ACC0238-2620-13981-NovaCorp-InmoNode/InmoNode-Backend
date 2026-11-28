package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects;

import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * The identity document of the buyer who separates a lot (US-19, Scenario 3): a DNI of 8 digits for a person or a RUC
 * of 11 digits for a company.
 *
 * @param type   {@code DNI} or {@code RUC}, in upper case
 * @param number its digits, without spaces
 */
public record BuyerDocument(String type, String number) {

    public BuyerDocument {
        type = normalized(type).toUpperCase(Locale.ROOT);
        number = normalized(number);
        var valid = switch (type) {
            case "DNI" -> number.matches("[0-9]{8}");
            case "RUC" -> number.matches("[0-9]{11}");
            default -> throw new IllegalArgumentException("documentType must be DNI or RUC");
        };
        if (!valid) {
            throw new IllegalArgumentException("documentNumber must have 8 digits for a DNI or 11 for a RUC");
        }
    }

    private static String normalized(@Nullable String value) {
        return value == null ? "" : value.strip();
    }
}
