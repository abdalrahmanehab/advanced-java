package com.pioneers.jpa.utils;

import java.util.UUID;

/**
 * Generates identifiers for application entities.
 *
 * @author abdelaziz
 */
public final class IdHelper {

    private IdHelper() {
        throw new AssertionError("Utility Class");
    }

    /**
     * Generates a random version 4 UUID.
     *
     * @return new UUID
     */
    public static UUID randomUuidV4() {
        return UUID.randomUUID();
    }
}
