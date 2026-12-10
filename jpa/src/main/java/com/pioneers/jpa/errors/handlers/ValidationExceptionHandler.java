package com.pioneers.jpa.errors.handlers;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.pioneers.jpa.errors.models.ErrorResponse;
import com.pioneers.jpa.errors.models.GenericResponse;

import lombok.extern.slf4j.Slf4j;

import static com.pioneers.jpa.utils.times.TimeHelper.currentTimestamp;

/**
 * Converts validation failures to HTTP 400 error responses.
 *
 * @author abdelaziz
 */
@Slf4j
@RestControllerAdvice
public class ValidationExceptionHandler {
    private static final int REQUEST_BODY_ERROR_CODE = 9000;
    private static final int CONSTRAINT_ERROR_CODE = 9100;

    /**
     * Formats invalid request fields.
     *
     * @param e validation exception
     * @return field error responses
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(exception = MethodArgumentNotValidException.class)
    public GenericResponse<List<ErrorResponse>> handleMethodArgumentNotValidException(
            final MethodArgumentNotValidException e
    ) {
        final List<ErrorResponse> errorResponseList = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::from)
                .toList();

        return new GenericResponse<>(REQUEST_BODY_ERROR_CODE, currentTimestamp(), errorResponseList);
    }

    /**
     * Formats constraint violations.
     *
     * @param e constraint violation exception
     * @return constraint error responses
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(exception = ConstraintViolationException.class)
    public GenericResponse<List<ErrorResponse>> handleConstraintViolationException(
            final ConstraintViolationException e
    ) {
        final List<ErrorResponse> errorResponseList = e.getConstraintViolations().stream()
                .toList()
                .stream()
                .map(this::from)
                .toList();
        return new GenericResponse<>(CONSTRAINT_ERROR_CODE, currentTimestamp(), errorResponseList);
    }

    private ErrorResponse from(final ConstraintViolation<?> constraintViolation) {
        final AtomicReference<String> fieldName = new AtomicReference<>();
        constraintViolation.getPropertyPath()
                .forEach(node -> {
                    if (isNodeKindParameter(node.getKind())) {
                        fieldName.set(node.getName());
                    }
                });
        return new ErrorResponse(fieldName.get(), constraintViolation.getMessage());
    }

    private boolean isNodeKindParameter(final ElementKind elementKind) {
        return ElementKind.PARAMETER.equals(elementKind);
    }

    private ErrorResponse from(final FieldError fieldError) {
        return new ErrorResponse(fieldError.getField(), fieldError.getDefaultMessage());
    }
}
