package com.pioneers.jpa.errors.models;

import java.sql.Timestamp;

/**
 * Error response envelope with an application code and timestamp.
 *
 * @author abdelaziz
 * @param code      application error code
 * @param timestamp time of the error
 * @param body      error payload
 * @param <T>       type of the response body
 */
public record GenericResponse<T>(int code, Timestamp timestamp, T body) {
}
