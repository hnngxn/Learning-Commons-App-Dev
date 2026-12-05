package com.group3.learningcommonsproject.service;

import java.time.LocalDate;

/** Details needed to notify both people about a saved point entry. */
public record PointEntrySubmitted(
        Long entryId,
        String submitterName,
        String submitterEmail,
        String supervisorName,
        String supervisorEmail,
        String staffName,
        String eventName,
        String eventType,
        int pointsApplied,
        LocalDate eventDate,
        LocalDate submittedDate,
        String comments
) {
}