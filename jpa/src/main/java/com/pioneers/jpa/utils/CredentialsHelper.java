package com.pioneers.jpa.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Optional;

import com.pioneers.jpa.errors.exceptions.CredentialsException;

/**
 * Provides password hashing for student credentials.
 *
 * @author abdelaziz
 */
public final class CredentialsHelper {

    private CredentialsHelper() {
        throw new AssertionError("Cannot be instantiated");
    }

    /**
     * Hashes a password using SHA-256 and Base64.
     *
     * @param password password to hash
     * @return Base64 encoded digest
     * @throws CredentialsException if the password is null or SHA-256 is unavailable
     */
    public static String hashPassword(final String password) throws CredentialsException {
        Optional.ofNullable(password)
                .orElseThrow(() -> new CredentialsException("Password cannot be null"));

        final byte[] hash;
        try {
            final MessageDigest md = MessageDigest.getInstance("SHA-256");
            hash = md.digest(password.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new CredentialsException("SHA-256 algorithm not found");
        }

        return Base64.getEncoder().encodeToString(hash);
    }
}
