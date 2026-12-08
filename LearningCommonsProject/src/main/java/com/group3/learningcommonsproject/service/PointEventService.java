package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.PointEventDto;
import com.group3.learningcommonsproject.entity.PointEvent;
import com.group3.learningcommonsproject.errorResponses.BadRequest;
import com.group3.learningcommonsproject.errorResponses.ResourceNotFoundException;
import com.group3.learningcommonsproject.repository.PointEventRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Validates and manages point-event definitions for both REST and page controllers.
 */
@Service
public class PointEventService {

    /** Category used for events that award points. */
    public static final String BONUS = "Bonus";
    /** Category used for events that deduct points. */
    public static final String INFRACTION = "Infraction";

    private final PointEventRepository pointEventRepository;

    /**
     * Creates the service with its persistence repository.
     *
     * @param pointEventRepository repository used to load and save point events
     */
    public PointEventService(PointEventRepository pointEventRepository) {
        this.pointEventRepository = pointEventRepository;
    }

    /**
     * Returns all events ordered by category and then event name.
     *
     * @return point-event DTOs in display order
     */
    public List<PointEventDto> findAll() {
        return pointEventRepository.findAll(Sort.by("eventType", "eventName"))
                .stream()
                .map(PointEventService::toDto)
                .toList();
    }

    /**
     * Finds an event by identifier and converts it to a DTO.
     *
     * @param id identifier of the event
     * @return the matching event as a DTO
     * @throws ResourceNotFoundException if no event has the identifier
     */
    public PointEventDto findById(Long id) {
        return toDto(getOrThrow(id));
    }

    /**
     * Validates and persists a new event. Its category is fixed at creation time.
     *
     * @param request event details to validate and create
     * @return the persisted event
     * @throws BadRequest if the request violates event rules
     */
    @Transactional
    public PointEventDto create(PointEventDto request) {
        throwIfInvalid(request, request.getEventType());

        PointEvent event = new PointEvent();
        event.setEventType(request.getEventType());
        applyEditableFields(event, request);
        return toDto(pointEventRepository.save(event));
    }

    /**
     * Validates and persists changes to an event without allowing its category to change.
     *
     * @param id identifier of the event to update
     * @param request new event values; a null active value leaves the stored value unchanged
     * @return the persisted event
     * @throws ResourceNotFoundException if no event has the identifier
     * @throws BadRequest if the request violates event rules
     */
    @Transactional
    public PointEventDto update(Long id, PointEventDto request) {
        PointEvent event = getOrThrow(id);
        throwIfInvalid(request, event.getEventType());

        applyEditableFields(event, request);
        if (request.getActive() != null) {
            event.setActive(request.getActive()); // deactivate instead of delete
        }
        return toDto(pointEventRepository.save(event));
    }

    /**
     * Checks whether a point-event request satisfies the rules for the given category.
     *
     * @param request event values to validate
     * @param eventType category to validate against
     * @return a validation message, or {@code null} when the request is valid
     */
    public static String validate(PointEventDto request, String eventType) {
        if (request.getEventName() == null || request.getEventName().isBlank()) {
            return "Name is required.";
        }
        if (!BONUS.equals(eventType) && !INFRACTION.equals(eventType)) {
            return "Pick Bonus or Infraction.";
        }
        if (request.getMinPoints() == null || request.getMaxPoints() == null) {
            return "Min and max points are required.";
        }
        if (request.getMinPoints() > request.getMaxPoints()) {
            return "Min points can't be more than max points.";
        }
        if (BONUS.equals(eventType) && request.getMinPoints() < 1) {
            return "Bonus points must be positive.";
        }
        if (INFRACTION.equals(eventType) && request.getMaxPoints() > -1) {
            return "Infraction points must be negative, for example -20 to -1.";
        }
        return null;
    }

    /**
     * Throws a {@link BadRequest} when the supplied event values are invalid.
     *
     * @param request event values to validate
     * @param eventType category to validate against
     */
    private static void throwIfInvalid(PointEventDto request, String eventType) {
        String error = validate(request, eventType);
        if (error != null) {
            throw new BadRequest(error);
        }
    }

    /**
     * Copies the user-editable fields from a DTO to an entity.
     *
     * @param event entity whose editable fields are updated
     * @param request DTO containing the new field values
     */
    private static void applyEditableFields(PointEvent event, PointEventDto request) {
        event.setEventName(request.getEventName().trim());
        event.setMinPoints(request.getMinPoints());
        event.setMaxPoints(request.getMaxPoints());
    }

    /**
     * Loads an event or raises the application's not-found exception.
     *
     * @param id identifier of the event to load
     * @return the matching entity
     * @throws ResourceNotFoundException if no event has the identifier
     */
    private PointEvent getOrThrow(Long id) {
        return pointEventRepository.findById(id).orElseThrow(ResourceNotFoundException::new);
    }

    /**
     * Converts a persisted event entity to its API DTO representation.
     *
     * @param event entity to convert
     * @return the corresponding event DTO
     */
    private static PointEventDto toDto(PointEvent event) {
        return new PointEventDto(event.getId(), event.getEventName(), event.getEventType(),
                event.getMinPoints(), event.getMaxPoints(), event.isActive());
    }
}
