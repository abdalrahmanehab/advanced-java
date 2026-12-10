package com.pioneers.jpa.utils.validators.custominterface;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import lombok.extern.slf4j.Slf4j;

/**
 * Checks an integer against the inclusive range specified by {@link Age}.
 *
 * @author abdelaziz
 * @see Age
 */
@Slf4j
public class AgeValidator implements ConstraintValidator<Age, Integer> {

    private int min;
    private int max;

    /**
     * Reads the inclusive age bounds from the annotation.
     *
     * @param constraintAnnotation age constraint configuration
     */
    @Override
    public void initialize(Age constraintAnnotation) {
        min = constraintAnnotation.min();
        max = constraintAnnotation.max();

        log.debug("initialize(), initialized the AgeValidator class with min = [{}], max = [{}]", min, max);
    }

    /**
     * Checks the configured inclusive age range.
     *
     * @param value   age to check; null is invalid
     * @param context validation context
     * @return true if the age is in range
     */
    @Override
    public boolean isValid(Integer value, ConstraintValidatorContext context) {
        log.debug("isValid(), implementing the logic for @Age");
        if (value == null) {
            return false;
        }

        return value >= min && value <= max;
    }
}
