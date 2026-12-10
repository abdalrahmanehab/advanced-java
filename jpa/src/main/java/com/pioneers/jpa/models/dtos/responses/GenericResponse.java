package com.pioneers.jpa.models.dtos.responses;

/**
 * Response envelope with a message and a body of type {@code T}.
 *
 * @author abdelaziz
 * @param message response message
 * @param body    response payload
 * @param <T>     type of the response body
 */
public record GenericResponse<T>(String message, T body) {
}
