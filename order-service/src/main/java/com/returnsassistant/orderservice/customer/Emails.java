package com.returnsassistant.orderservice.customer;

import java.util.Locale;

/** Email helpers shared by lookups. */
public final class Emails {

    private Emails() {
    }

    /**
     * Normalises an email for lookup: trims whitespace and lowercases it.
     * Customer emails are stored lowercase, so this makes matching case-insensitive.
     */
    public static String normalize(String email) {
        if (email == null) {
            throw new IllegalArgumentException("email must not be null");
        }
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
