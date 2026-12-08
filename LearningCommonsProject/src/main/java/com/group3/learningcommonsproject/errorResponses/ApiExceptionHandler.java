package com.group3.learningcommonsproject.errorResponses;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Converts application exceptions into consistent REST API error responses.
 *
 * This advice is limited to REST controllers so page controllers can render errors in forms.
 */
@RestControllerAdvice(annotations = org.springframework.web.bind.annotation.RestController.class)
public class ApiExceptionHandler {

    /**
     * Maps a business-rule validation failure to an HTTP 400 response.
     *
     * @param ex validation failure containing a client-safe explanation
     * @return a map containing the validation error message under the {@code error} key
     */
    @ExceptionHandler(BadRequest.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadRequest(BadRequest ex) {
        return Map.of("error", ex.getMessage());
    }
}
