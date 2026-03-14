package com.example.project.exceptions;

public class AlreadySubscribedException extends  RuntimeException {
    public AlreadySubscribedException(String message) {
        super(message);
    }
}
