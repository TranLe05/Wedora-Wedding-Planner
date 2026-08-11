package com.wedora.backend.shared.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException (String resource, Object id){
        super(resource + " không tồn tại với id: " + id);
    }
}
