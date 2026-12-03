package com.financemanager.service;

/** Invalid user input. The message is written for the user and shown as-is in the UI. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
