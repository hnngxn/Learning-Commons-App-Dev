package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.EventSubmissionRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/** Unit tests for {@link BulkIntakeService}. */
@ExtendWith(MockitoExtension.class)
class BulkIntakeServiceTest {

    @Mock
    private EventSubmissionService submissionService;

    @InjectMocks
    private BulkIntakeService bulkIntakeService;

    @Test
    void savesOneEntryPerSelectedStaffMember() {
        int saved = bulkIntakeService.submitForAll(List.of(1L, 2L, 3L), 5L, 10,
                LocalDate.of(2026, 12, 2), "", "Han");

        assertEquals(3, saved);
        verify(submissionService, times(3)).submit(any(EventSubmissionRequest.class), anyString());
    }

    @Test
    void ignoresDuplicateStaffIds() {
        int saved = bulkIntakeService.submitForAll(List.of(1L, 1L, 2L), 5L, 10,
                LocalDate.of(2026, 12, 2), "", "Han");

        assertEquals(2, saved);
        verify(submissionService, times(2)).submit(any(EventSubmissionRequest.class), anyString());
    }

    @Test
    void rejectsEmptySelection() {
        assertThrows(ResponseStatusException.class, () ->
                bulkIntakeService.submitForAll(List.of(), 5L, 10, LocalDate.of(2026, 12, 2), "", "Han"));
        verify(submissionService, never()).submit(any(), anyString());
    }
}