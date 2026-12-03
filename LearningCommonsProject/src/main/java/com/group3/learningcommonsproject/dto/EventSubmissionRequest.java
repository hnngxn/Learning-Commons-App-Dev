package com.group3.learningcommonsproject.dto;

import java.time.LocalDate;

/**
 * @param staffId selected staff identifier
 * @param pointEventId selected event identifier
 * @param points positive entered magnitude
 * @param eventDate event date
 * @param comments additional details
 * @param enteredBy person recording the entry
 * @param enteredByEmail email address for the submitter's notification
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