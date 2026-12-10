package com.pioneers.jpa.utils;

/**
 * Builds a student's full name from its parts.
 *
 * @author abdelaziz
 */
public final class NameBuilder {

    private NameBuilder() {
        throw new AssertionError("Cannot be instantiated");
    }

    /**
     * Joins names with a space.
     *
     * @param firstName  first name
     * @param secondName second name
     * @return full name
     */
    public static String buildFullName(final String firstName, final String secondName) {
        return firstName + " " + secondName;
    }
}
