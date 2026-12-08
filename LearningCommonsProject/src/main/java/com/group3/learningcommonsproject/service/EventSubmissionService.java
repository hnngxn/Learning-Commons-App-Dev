package com.group3.learningcommonsproject.service;

import com.group3.learningcommonsproject.dto.EventSubmissionRequest;
import com.group3.learningcommonsproject.entity.EventLog;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.repository.EventLogRepository;
import com.group3.learningcommonsproject.repository.PointEventRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Saves a point entry and its staff balance atomically, retaining a unique submission token and receipt snapshots. */
@Service
public class EventSubmissionService {

    private final StaffInfoRepository staff;
    private final PointEventRepository pointEvents;
    private final EventLogRepository eventLogs;
    private final PointCalculationService calculator;
    private final ApplicationEventPublisher events;

    /**
     * @param staff staff lookup and balance lock
     * @param pointEvents event definitions
     * @param eventLogs original entry persistence
     * @param calculator signed adjustment validator
     */
    public EventSubmissionService(
            StaffInfoRepository staff,
            PointEventRepository pointEvents,
            EventLogRepository eventLogs,
            PointCalculationService calculator,
            ApplicationEventPublisher events
    ) {
        this.staff = staff;
        this.pointEvents = pointEvents;
        this.eventLogs = eventLogs;
        this.calculator = calculator;
        this.events = events;
    }

    /**
     * Locks the staff row, validates the draft and saves the entry plus updated balance in one transaction.
     * @param request reviewed entry fields
     * @param token canonical UUID used to reject an already-saved submission
     * @return saved event-log identifier
     * @throws ResponseStatusException for invalid input, a missing resource or a conflicting submission/balance
     */
    @Transactional
    public Long submit(EventSubmissionRequest request, String token) {
        if (request == null
                || request.staffId() == null || request.staffId() <= 0
                || request.pointEventId() == null || request.pointEventId() <= 0
                || request.eventDate() == null
                || request.enteredBy() == null
                || request.enteredBy().isBlank()
                || request.enteredBy().length() > 255
                || (request.comments() != null
                && request.comments().length() > 255)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide valid staff, event, date, entered-by name, and details."
            );
        }

        LocalDate today = LocalDate.now();
        if (request.eventDate().isAfter(today) || request.eventDate().isBefore(today.minusDays(30))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Event date must be today or within the last 30 days.");
        }

        try {
            if (token == null || !UUID.fromString(token).toString().equals(token)) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid submission token."
            );
        }

        var employee = staff.findByIdForUpdate(request.staffId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff member not found."
                ));

        // Check after locking, so requests for this staff member are serialized.
        if (eventLogs.findBySubmissionToken(token).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This submission has already been saved."
            );
        }

        var event = pointEvents.findById(request.pointEventId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Point event not found."
                ));

        // Deactivation may happen after a user opens the form or reviews a draft.
        if (!event.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This point event is inactive.");
        }

        if ("Infraction".equalsIgnoreCase(event.getEventType())
                && (request.comments() == null || request.comments().isBlank())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Additional details are required for infractions."
            );
        }

        // Legacy staff rows may not have a balance; require one before calculating.
        if (employee.getCurrentPoints() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "The staff member has no point balance."
            );
        }

        int applied = calculator.calculatePointsApplied(event, request.points());
        int balanceAfter;

        try {
            balanceAfter = Math.addExact(employee.getCurrentPoints(), applied);
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "The resulting balance is out of range."
            );
        }

        EventLog log = new EventLog();
        log.setStaff(employee);
        log.setPointEvent(event);
        log.setPointsApplied(applied);
        log.setEventDate(request.eventDate());
        log.setComments(
                request.comments() == null ? null : request.comments().strip()
        );
        log.setSubmissionToken(token);
        log.setBalanceAfter(balanceAfter);
        log.setPositionAtEntry(employee.getPosition1());
        log.setSupervisorAtEntry(employee.getSupervisor1());
        log.setEnteredBy(request.enteredBy().strip());

        employee.setCurrentPoints(balanceAfter);

        EventLog saved = eventLogs.saveAndFlush(log);
        var submitterMatches = staff.findByFullNameIgnoreCase(request.enteredBy().strip());
        String submitterName = request.enteredBy().strip();
        String submitterEmail = request.enteredByEmail() == null
                ? "" : request.enteredByEmail().strip();
        if (submitterMatches.size() == 1
                && submitterMatches.get(0).getEmail() != null
                && !submitterMatches.get(0).getEmail().isBlank()) {
            submitterName = submitterMatches.get(0).getFullName();
            submitterEmail = submitterMatches.get(0).getEmail();
        }

        String supervisorName = employee.getSupervisor1() == null
                ? null : employee.getSupervisor1().strip();

        var supervisorMatches = supervisorName == null || supervisorName.isBlank()
                ? List.<StaffInfo>of()
                : staff.findByFullNameIgnoreCase(supervisorName);

        String supervisorEmail = supervisorMatches.size() == 1
                && supervisorMatches.get(0).isEmailVerified()
                && supervisorMatches.get(0).getEmail() != null
                && !supervisorMatches.get(0).getEmail().isBlank()
                ? supervisorMatches.get(0).getEmail().strip()
                : null;

        events.publishEvent(new PointEntrySubmitted(
                saved.getId(),
                submitterName,
                submitterEmail,
                supervisorName,
                supervisorEmail,
                employee.getFullName(),
                event.getEventName(),
                event.getEventType(),
                applied,
                request.eventDate(),
                LocalDate.now(),
                request.comments() == null ? "" : request.comments().strip()
        ));

        return saved.getId();
    }
}