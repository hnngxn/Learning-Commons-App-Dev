package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.EventLogDto;
import com.group3.learningcommonsproject.entity.EventLog;
import com.group3.learningcommonsproject.repository.EventLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only history mapping from PR #72, ordered by event date and then record ID. */
@Service
@Transactional(readOnly = true)
public class EventLogService {

    private final EventLogRepository eventLogRepository;

    /**
     * @param eventLogRepository original point-entry persistence
     */
    public EventLogService(EventLogRepository eventLogRepository) {
        this.eventLogRepository = eventLogRepository;
    }

    /**
     * @return history rows ordered newest first by event date and ID
     */
    public List<EventLogDto> getAllEventLogs() {
        return eventLogRepository.findAllByOrderByEventDateDescIdDesc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * @param log original point entry
     * @return history DTO with nullable relation IDs preserved
     */
    private EventLogDto toDto(EventLog log) {
        Long staffId = log.getStaff() != null ? log.getStaff().getId() : null;
        Long pointEventId = log.getPointEvent() != null ? log.getPointEvent().getId() : null;
        return new EventLogDto(
                log.getId(),
                staffId,
                pointEventId,
                log.getPointsApplied(),
                log.getEventDate(),
                log.getComments()
        );
    }
}