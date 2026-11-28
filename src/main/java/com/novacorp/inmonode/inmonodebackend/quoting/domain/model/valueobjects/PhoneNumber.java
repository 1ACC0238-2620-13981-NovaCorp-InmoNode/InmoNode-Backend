package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects;

/**
 * The phone where the sales team reaches the buyer (US-19, Scenario 3). Spaces, hyphens, dots and parentheses are
 * dropped; what remains is 7 to 15 digits with an optional leading {@code +}, as in {@code 987654321} or
 * {@code +51987654321}.
 *
 * @param value the number without separators
 */
public record PhoneNumber(String value) {

    public PhoneNumber {
        value = value == null ? "" : value.replaceAll("[\\s.()-]", "");
        if (!value.matches("\\+?[0-9]{7,15}")) {
            throw new IllegalArgumentException("phone must have 7 to 15 digits, optionally after a leading +");
        }
    }
}
