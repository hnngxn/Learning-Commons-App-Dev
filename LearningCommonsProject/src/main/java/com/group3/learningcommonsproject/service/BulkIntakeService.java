package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.EventSubmissionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

/**
 * Applies one point event to many staff members at once (screen 07, bulk intake).
 * Reuses {@link EventSubmissionService} for each staff member so the same
 * validation and balance rules apply as for a single entry.
 */
@Service
public class BulkIntakeService {

    private final EventSubmissionService submissionService;

    /**
     * @param submissionService saves a single entry and updates the staff balance
     */
    public BulkIntakeService(EventSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    /**
     * Saves the same event for every selected staff member in one transaction.
     * If any entry fails validation, nothing is saved (all-or-nothing).
     *
     * @param staffIds    selected staff identifiers (duplicates are ignored)
     * @param pointEventId selected active point event
     * @param points      positive point amount; the sign comes from the event type
     * @param eventDate   date of the event
     * @param comments    details, required for infractions
     * @param enteredBy   person recording the entries
     * @return number of entries saved
     * @throws ResponseStatusException 400 when no staff member is selected,
     *         or any error from {@link EventSubmissionService#submit}
     */
    @Transactional
    public int submitForAll(List<Long> staffIds, Long pointEventId, Integer points,
                            LocalDate eventDate, String comments, String enteredBy) {
        if (staffIds == null || staffIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one staff member.");
        }

        var uniqueIds = new LinkedHashSet<>(staffIds);
        for (Long staffId : uniqueIds) {
            var request = new EventSubmissionRequest(staffId, pointEventId, points, eventDate, comments, enteredBy);
            submissionService.submit(request, UUID.randomUUID().toString());
        }
        return uniqueIds.size();
    }
}