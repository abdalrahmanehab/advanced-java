package com.pioneers.jpa.errors.exceptions;

import java.sql.Timestamp;

import com.pioneers.jpa.utils.times.TimeHelper;

import lombok.EqualsAndHashCode;
import lombok.Getter;

/**
 * Signals that a student operation failed.
 *
 * @author abdelaziz
 */
@Getter
@EqualsAndHashCode(callSuper = false)
public class StudentException extends RuntimeException {
    /**
     * Application error code for this exception.
     */
    public static final int CODE = 1000;
    /**
     * Error category included in the response.
     */
    public static final String MESSAGE = "studentError";
    private final String description;
    private final Timestamp currentTimestamp = TimeHelper.currentTimestamp();

    /**
     * Creates a student error.
     *
     * @param description explanation returned to the client
     */
    public StudentException(String description) {
        super(description);

        this.description = description;
    }
}
