package com.company.employeeapp.util;

/**
 * Thrown when the JSON returned by the REST API cannot be parsed
 * into EmployeeVO objects (malformed JSON, unexpected structure, etc).
 */
public class InvalidJsonException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidJsonException(String message) {
        super(message);
    }

    public InvalidJsonException(String message, Throwable cause) {
        super(message, cause);
    }
}
