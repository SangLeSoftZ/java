package com.example.demo.exception;

// Ném khi tìm không thấy resource trong DB → HTTP 404
public class ResourceNotFoundException extends RuntimeException {

    private final String resourceName;
    private final Long   resourceId;

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " không tìm thấy với ID: " + id);
        this.resourceName = resourceName;
        this.resourceId   = id;
    }

    public String getResourceName() { return resourceName; }
    public Long   getResourceId()   { return resourceId; }
}
