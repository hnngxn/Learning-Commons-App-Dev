package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.PointEventDto;
import com.group3.learningcommonsproject.service.PointEventService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Exposes the point-event management REST API.
 *
 * <p>Business validation and persistence are delegated to {@link PointEventService} so the API
 * follows the same rules as the administration pages.</p>
 */
@RestController
@RequestMapping("/api/point-events")
public class PointEventController {

    private final PointEventService pointEventService;

    /**
     * Creates the controller with its point-event service.
     *
     * @param pointEventService service that validates and manages point events
     */
    public PointEventController(PointEventService pointEventService) {
        this.pointEventService = pointEventService;
    }

    /**
     * Lists point-event definitions ordered by category and name.
     *
     * @return all point-event definitions
     */
    @GetMapping
    public List<PointEventDto> getAllPointEvents() {
        return pointEventService.findAll();
    }

    /**
     * Creates a point-event definition.
     *
     * @param request event details to validate and create
     * @return the created event
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PointEventDto createPointEvent(@RequestBody PointEventDto request) {
        return pointEventService.create(request);
    }

    /**
     * Updates an existing point-event definition.
     *
     * @param id identifier of the event to update
     * @param request updated event details
     * @return the updated event
     */
    @PutMapping("/{id}")
    public PointEventDto updatePointEvent(@PathVariable Long id, @RequestBody PointEventDto request) {
        return pointEventService.update(id, request);
    }
}
