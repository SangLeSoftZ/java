package com.example.demo.exception;

// Ném khi vi phạm logic nghiệp vụ → HTTP 409 Conflict
public class BusinessException extends RuntimeException {

    private final String field;
    private final Object value;

    public BusinessException(String field, Object value, String message) {
        super(message);
        this.field = field;
        this.value = value;
    }

    public String getField() { return field; }
    public Object getValue() { return value; }
}
