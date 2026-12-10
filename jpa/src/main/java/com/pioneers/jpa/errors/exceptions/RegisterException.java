package com.pioneers.jpa.errors.exceptions;

import java.sql.Timestamp;

import com.pioneers.jpa.utils.times.TimeHelper;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * Signals that student registration failed.
 *
 * @author abdelaziz
 */
@Slf4j
@Getter
@EqualsAndHashCode(callSuper = false)
public class RegisterException extends RuntimeException {

    /**
     * Application error code for this exception.
     */
    public static final int CODE = 3000;
    /**
     * Error category included in the response.
     */
    public static final String MESSAGE = "registrationError";

    private final String description;
    private final Timestamp currentTimestamp = TimeHelper.currentTimestamp();

    /**
     * Creates a register error.
     *
     * @param description explanation returned to the client
     * @param logMessage  diagnostic message written to the log
     */
    public RegisterException(String description, String logMessage) {
        super(description);

        this.description = description;

        log.error(logMessage);
    }
}
