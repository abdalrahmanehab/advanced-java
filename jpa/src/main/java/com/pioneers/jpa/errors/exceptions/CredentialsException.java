package com.pioneers.jpa.errors.exceptions;

import java.sql.Timestamp;

import com.pioneers.jpa.utils.times.TimeHelper;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Signals a failure while processing credentials.
 *
 * @author abdelaziz
 */
@Getter
@EqualsAndHashCode(callSuper = false)
public class CredentialsException extends RuntimeException {
    /**
     * Application error code for this exception.
     */
    public static final int CODE = 6000;
    /**
     * Error category included in the response.
     */
    public static final String MESSAGE = "credentialsError";

    private final String description;
    private final Timestamp currentTimestamp = TimeHelper.currentTimestamp();

    /**
     * Creates a credentials error.
     *
     * @param description explanation returned to the client
     */
    public CredentialsException(String description) {
        super(description);

        this.description = description;
    }
}
