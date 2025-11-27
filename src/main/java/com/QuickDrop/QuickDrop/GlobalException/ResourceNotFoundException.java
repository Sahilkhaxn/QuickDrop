package com.QuickDrop.QuickDrop.GlobalException;

public class ResourceNotFoundException extends QuickDropException {
    public ResourceNotFoundException(String resource, String id) {
        super(resource + " not found with id: " + id);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
