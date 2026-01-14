package com.wolfforge.nlb.core.backend.exception;

public class NoBackendAvailableException extends RuntimeException {
    public NoBackendAvailableException(String message) {
        super(message);
    }
}
