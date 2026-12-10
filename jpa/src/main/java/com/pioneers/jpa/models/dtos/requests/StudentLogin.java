package com.pioneers.jpa.models.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

/**
 * Credentials supplied for student login.
 *
 * @author abdelaziz
 * @param email    student email
 * @param password student password
 */
public record StudentLogin(
        @Email(message = "Email must be valid")
        String email,
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{9,31}$",
                message = "Password doesn't meed the criteria")
        String password) {

    @Override
    public String toString() {
        return "StudentLogin{" +
                "email='" + email + '\'' +
                ", password='**********'" +
                '}';
    }
}
