package com.my.core.impl.exception;

public class JcrVersionServiceException extends RuntimeException {

    public JcrVersionServiceException(String message) {
        super(message);
    }

    public JcrVersionServiceException(Exception exception) {
        super(exception);
    }
}
