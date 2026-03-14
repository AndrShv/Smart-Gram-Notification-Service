package com.example.project.exceptions;

public class ProfileAlreadyExistedException extends RuntimeException {
    public ProfileAlreadyExistedException(String message) {
        super(message);
    }
}
