package com.pioneers.jpa.errors.handlers;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.pioneers.jpa.errors.exceptions.CredentialsException;
import com.pioneers.jpa.errors.exceptions.LoginException;
import com.pioneers.jpa.errors.exceptions.LogoutException;
import com.pioneers.jpa.errors.exceptions.RegisterException;
import com.pioneers.jpa.errors.models.ErrorResponse;
import com.pioneers.jpa.errors.models.GenericResponse;

import lombok.extern.slf4j.Slf4j;

/**
 * Converts authentication exceptions to API error responses.
 *
 * @author abdelaziz
 */
@Slf4j
@RestControllerAdvice
public class AuthStudentHandler {

    /**
     * Formats a registration error.
     *
     * @param e registration exception
     * @return error response
     */
    @ExceptionHandler(exception = RegisterException.class)
    public GenericResponse<?> handleRegisterException(final RegisterException e) {
        return new GenericResponse<>(
                RegisterException.CODE,
                e.getCurrentTimestamp(),
                new ErrorResponse(RegisterException.MESSAGE, e.getDescription())
        );
    }

    /**
     * Formats a logout error.
     *
     * @param e logout exception
     * @return error response
     */
    @ExceptionHandler(exception = LogoutException.class)
    public GenericResponse<?> handleLogoutException(final LogoutException e) {
        return new GenericResponse<>(
                LogoutException.CODE,
                e.getCurrentTimestamp(),
                new ErrorResponse(LogoutException.MESSAGE, e.getDescription())
        );
    }

    /**
     * Formats a login error.
     *
     * @param e login exception
     * @return error response
     */
    @ExceptionHandler(exception = LoginException.class)
    public GenericResponse<?> handleLoginException(final LoginException e) {
        return new GenericResponse<>(
                LoginException.CODE,
                e.getCurrentTimestamp(),
                new ErrorResponse(LoginException.MESSAGE, e.getDescription())
        );
    }

    /**
     * Formats a credentials error.
     *
     * @param e credentials exception
     * @return error response
     */
    @ExceptionHandler(exception = CredentialsException.class)
    public GenericResponse<?> handleCredentialsException(final CredentialsException e) {
        return new GenericResponse<>(
                CredentialsException.CODE,
                e.getCurrentTimestamp(),
                new ErrorResponse(CredentialsException.MESSAGE, e.getDescription())
        );
    }
}
