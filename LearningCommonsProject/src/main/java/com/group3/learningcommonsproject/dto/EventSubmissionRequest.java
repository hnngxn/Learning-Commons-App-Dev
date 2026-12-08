package com.group3.learningcommonsproject.dto;

import java.time.LocalDate;

/**
 * Reviewed entry fields; point sign is assigned by the event category.
 *
 * @param staffId selected staff identifier
 * @param pointEventId selected event identifier
 * @param points positive entered magnitude
 * @param eventDate date of the event
 * @param comments additional details, required for infractions
 * @param enteredBy person recording the entry
 * @param enteredByEmail optional fallback contact email when no staff account matches the submitter
 */
public record EventSubmissionRequest(
        Long staffId,
        Long pointEventId,
        Integer points,
        LocalDate eventDate,
        String comments,
        String enteredBy,
        String enteredByEmail
) {
}