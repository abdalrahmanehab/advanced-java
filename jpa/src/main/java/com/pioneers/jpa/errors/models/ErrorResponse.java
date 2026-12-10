package com.pioneers.jpa.errors.models;

/**
 * One application error with a message and description.
 *
 * @author abdelaziz
 * @param message     error category
 * @param description error details
 */
public record ErrorResponse(String message, String description) {
}
