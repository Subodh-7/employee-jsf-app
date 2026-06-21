package com.company.employeeapp.util;

/**
 * Thrown when the call to the external REST API fails
 * (connection refused, timeout, non-2xx response, etc).
 */
public class ApiFailureException extends Exception {

    private static final long serialVersionUID = 1L;

    public ApiFailureException(String message) {
        super(message);
    }

    public ApiFailureException(String message, Throwable cause) {
        super(message, cause);
    }
}
