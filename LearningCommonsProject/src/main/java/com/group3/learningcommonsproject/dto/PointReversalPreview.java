package com.group3.learningcommonsproject.dto;

import java.time.LocalDate;

/**
 * Read-only reversal preview; the balance is recalculated under a lock on submission.
 *
 * @param id original event-log identifier
 * @param staffName staff member's display name
 * @param programs current program names
 * @param position position recorded with the original entry
 * @param eventName original event name
 * @param eventType original event category
 * @param eventDate date of the original event
 * @param enteredBy person who recorded the original event
 * @param originalPoints original signed adjustment
 * @param adjustment signed offset, or null when calculation is invalid
 * @param currentPoints current staff balance
 * @param projectedPoints estimated balance after reversing
 * @param reversed whether a reversal already exists
 * @param reason saved reversal reason, if present
 * @param problem explanation when reversal is unavailable
 */
public record PointReversalPreview(Long id, String staffName, String programs,
        String position, String eventName, String eventType, LocalDate eventDate,
        String enteredBy, int originalPoints, Integer adjustment, Integer currentPoints,
        Integer projectedPoints, boolean reversed, String reason, String problem) {
}
