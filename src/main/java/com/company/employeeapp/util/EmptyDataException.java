package com.company.employeeapp.util;

/**
 * Thrown when the REST API call succeeds and the JSON is valid,
 * but no employee records are returned.
 */
public class EmptyDataException extends Exception {

    private static final long serialVersionUID = 1L;

    public EmptyDataException(String message) {
        super(message);
    }
}
