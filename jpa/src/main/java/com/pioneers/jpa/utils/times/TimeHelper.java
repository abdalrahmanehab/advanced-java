package com.pioneers.jpa.utils.times;

import java.sql.Timestamp;
import java.time.Instant;

/**
 * Provides timestamps for application events.
 *
 * @author abdelaziz
 */
public final class TimeHelper {

    private TimeHelper() {
        throw new AssertionError("Utility Class");
    }

    /**
     * Gets the current time.
     *
     * @return current SQL timestamp
     */
    public static Timestamp currentTimestamp() {
        return Timestamp.from(Instant.now());
    }
}
