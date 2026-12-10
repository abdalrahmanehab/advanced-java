package com.pioneers.jpa.errors.exceptions;

import java.sql.Timestamp;

import com.pioneers.jpa.utils.times.TimeHelper;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Signals that student login failed.
 *
 * @author abdelaziz
 */
@Getter
@EqualsAndHashCode(callSuper = false)
public class LoginException extends RuntimeException {
    /**
     * Application error code for this exception.
     */
    public static final int CODE = 5000;
    /**
     * Error category included in the response.
     */
    public static final String MESSAGE = "loginError";

    private final String description;
    private final Timestamp currentTimestamp = TimeHelper.currentTimestamp();

    /**
     * Creates a login error.
     *
     * @param description explanation returned to the client
     */
    public LoginException(String description) {
        super(description);

        this.description = description;
    }
}
