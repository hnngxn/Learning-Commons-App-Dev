package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.PointReversalRequest;
import com.group3.learningcommonsproject.dto.PointReversalResponse;
import com.group3.learningcommonsproject.service.PointReversalService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Exposes the audited point reversal operation through the REST API. */
@RestController
@RequestMapping("/api/event-logs")
public class PointReversalController {

    private final PointReversalService service;

    /**
     * @param service transactional reversal operation
     */
    public PointReversalController(PointReversalService service) {
        this.service = service;
    }

    /**
     * @param eventLogId original point-entry identifier
     * @param request required reversal explanation
     * @return saved reversal and resulting balance with HTTP 201
     */
    @PostMapping("/{eventLogId}/reversal")
    @ResponseStatus(HttpStatus.CREATED)
    public PointReversalResponse reverse(
            @PathVariable("eventLogId") Long eventLogId,
            @RequestBody PointReversalRequest request
    ) {
        return service.reverse(
                eventLogId,
                request == null ? null : request.reason()
        );
    }
}