package com.group3.learningcommonsproject.errorResponses;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Indicates that a requested persistent resource does not exist.
 */
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Resource not found")
public class ResourceNotFoundException extends RuntimeException {
    /**
     * Creates a resource-not-found exception.
     */
    public ResourceNotFoundException() {
        super();
    }
}