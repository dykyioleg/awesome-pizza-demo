package com.example.awesome_pizza_demo.exception;

/**
 * Error response DTO
 * Used to return error messages in a consistent format
 */
public class ErrorResponse {
    private String message;

    public ErrorResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

