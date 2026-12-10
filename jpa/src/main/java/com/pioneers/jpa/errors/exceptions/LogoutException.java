package com.pioneers.jpa.errors.exceptions;

import java.sql.Timestamp;

import com.pioneers.jpa.utils.times.TimeHelper;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Signals that student logout failed.
 *
 * @author abdelaziz
 */
@Getter
@EqualsAndHashCode(callSuper = false)
public class LogoutException extends RuntimeException {
    /**
     * Application error code for this exception.
     */
    public static final int CODE = 4000;
    /**
     * Error category included in the response.
     */
    public static final String MESSAGE = "logoutError";

    private final String description;
    private final Timestamp currentTimestamp = TimeHelper.currentTimestamp();

    /**
     * Creates a logout error.
     *
     * @param description explanation returned to the client
     */
    public LogoutException(String description) {
        super(description);

        this.description = description;
    }
}
