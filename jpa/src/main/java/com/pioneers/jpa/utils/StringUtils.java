package com.pioneers.jpa.utils;

/**
 * Provides common string predicates.
 *
 * @author abdelaziz
 */
public final class StringUtils {

    private StringUtils() {
        throw new AssertionError("Cannot be instantiated");
    }

    /**
     * Checks whether a string is null or blank.
     *
     * @param string value to check
     * @return true if null or blank
     */
    public static boolean isNullOrBlank(final String string) {
        return string == null || string.isBlank();
    }
}
