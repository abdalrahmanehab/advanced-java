package com.pioneers.jpa.utils.validators;

/**
 * Functional contract for validating a value of type {@code T}.
 *
 * @author abdelaziz
 * @param <T> type of value to validate
 */
@FunctionalInterface
public interface ValidatorService<T> {

    /**
     * Validates a value.
     *
     * @param t value to validate
     */
    void validate(T t);
}
