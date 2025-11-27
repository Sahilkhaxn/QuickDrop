package com.QuickDrop.QuickDrop.GlobalException;

public class QuickDropException extends RuntimeException {
    public QuickDropException(String message) {
        super(message);
    }public QuickDropException(String message, Throwable cause) {
        super(message, cause);
    }
}
