package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.SemesterPointResetRequest;
import com.group3.learningcommonsproject.dto.SemesterPointResetResponse;
import com.group3.learningcommonsproject.service.SemesterPointResetService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Exposes the explicit-roster semester reset operation through the REST API. */
@RestController
@RequestMapping("/api/semester-point-resets")
public class SemesterPointResetController {

    private final SemesterPointResetService service;

    /**
     * @param service transactional roster reset operation
     */
    public SemesterPointResetController(SemesterPointResetService service) {
        this.service = service;
    }

    /**
     * @param request semester and explicitly selected continuing staff
     * @return saved reset audit response with HTTP 201
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SemesterPointResetResponse reset(
            @RequestBody SemesterPointResetRequest request
    ) {
        return service.reset(request);
    }
}