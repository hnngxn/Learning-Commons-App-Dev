package com.group3.learningcommonsproject.dto;

import lombok.*;
import java.time.LocalDate;

/** Original event-log fields shared by the history page and API. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class EventLogDto {
    private Long id;
    private Long staffId;
    private Long pointEventId;
    private int pointsApplied;
    private LocalDate eventDate;
    private String comments;
}