package com.group3.learningcommonsproject.errorResponses;

/**
 * Indicates that a request violates a business rule and carries a message suitable for clients.
 */
public class BadRequest extends RuntimeException {
    /**
     * Creates a business-rule validation exception.
     *
     * @param message client-safe explanation of the invalid request
     */
    public BadRequest(String message) {
        super(message);
    }
}
