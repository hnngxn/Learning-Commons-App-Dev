package com.group3.learningcommonsproject.service;


import com.group3.learningcommonsproject.dto.PointReversalResponse;
import com.group3.learningcommonsproject.dto.PointReversalPreview;
import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.entity.EventLog;
import com.group3.learningcommonsproject.entity.PointReversal;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import com.group3.learningcommonsproject.repository.EventLogRepository;
import com.group3.learningcommonsproject.repository.PointReversalRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Preserves original entries while applying one audited offset per entry under database locks. */
@Service
public class PointReversalService {

    private final EventLogRepository eventLogs;
    private final StaffInfoRepository staff;
    private final PointReversalRepository reversals;
    private final EntityManager entityManager;

    /**
     * @param eventLogs original entries and their locks
     * @param staff shared staff rows and balance locks
     * @param reversals one reversal audit record per original entry
     * @param entityManager persistence context refreshed after the balance lock
     */
    public PointReversalService(
            EventLogRepository eventLogs,
            StaffInfoRepository staff,
            PointReversalRepository reversals,
            EntityManager entityManager
    ) {
        this.eventLogs = eventLogs;
        this.staff = staff;
        this.reversals = reversals;
        this.entityManager = entityManager;
    }

    /**
     * Loads a display snapshot without changing the original entry or staff balance.
     * @param eventLogId original entry identifier
     * @return preview including any existing reversal or invalid balance explanation
     */
    @Transactional(readOnly = true)
    public PointReversalPreview preview(Long eventLogId) {
        EventLog event = eventLogs.findById(eventLogId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Event log not found."));
        StaffInfo employee = event.getStaff();
        var saved = reversals.findByEventLog_Id(eventLogId);
        Integer offset = null;
        Integer projected = null;
        String problem = null;
        try {
            offset = Math.negateExact(event.getPointsApplied());
            if (employee.getCurrentPoints() == null) {
                problem = "The staff member has no point balance.";
            } else {
                projected = Math.addExact(employee.getCurrentPoints(), offset);
            }
        } catch (ArithmeticException error) {
            problem = "The point adjustment exceeds the supported range.";
        }
        String programNames = employee.getPrograms().stream()
                .map(program -> program.getProgramName()).sorted()
                .collect(java.util.stream.Collectors.joining(", "));
        return new PointReversalPreview(event.getId(), employee.getFullName(), programNames,
                event.getPositionAtEntry() != null ? event.getPositionAtEntry() : employee.getPosition1(),
                event.getPointEvent().getEventName(), event.getPointEvent().getEventType(),
                event.getEventDate(), event.getEnteredBy(), event.getPointsApplied(), offset,
                employee.getCurrentPoints(), projected, saved.isPresent(),
                saved.map(PointReversal::getReason).orElse(null), problem);
    }

    /**
     * Applies the negated original adjustment once, retaining the original entry and the reversal reason.
     * @param eventLogId original point-entry identifier
     * @param reason nonblank explanation of at most 255 trimmed characters
     * @return saved reversal identifier, adjustment and resulting staff balance
     * @throws ResponseStatusException for invalid input, a missing entry/staff row, or a duplicate/invalid reversal
     */
    @Transactional
    public PointReversalResponse reverse(Long eventLogId, String reason) {
        if (eventLogId == null || eventLogId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event log ID must be positive."
            );
        }

        if (reason == null || reason.isBlank()
                || reason.strip().length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A reversal reason of 1–255 characters is required."
            );
        }

        EventLog event = eventLogs.findByIdForUpdate(eventLogId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event log not found."
                ));

        if (reversals.existsByEventLog_Id(eventLogId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "This entry has already been reversed."
            );
        }

        StaffInfo employee = staff.findByIdForUpdate(event.getStaff().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Staff member not found."
                ));

        // Reload the balance after acquiring the staff lock.
        entityManager.refresh(employee, LockModeType.PESSIMISTIC_WRITE);

        if (employee.getCurrentPoints() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "The staff member has no point balance."
            );
        }

        int adjustment;
        int updatedPoints;

        try {
            adjustment = Math.negateExact(event.getPointsApplied());
            updatedPoints = Math.addExact(
                    employee.getCurrentPoints(), adjustment
            );
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The point adjustment exceeds the supported range."
            );
        }

        employee.setCurrentPoints(updatedPoints);

        PointReversal reversal = new PointReversal();
        reversal.setEventLog(event);
        reversal.setPointsAdjustment(adjustment);
        reversal.setReason(reason.strip());

        PointReversal saved = reversals.saveAndFlush(reversal);

        return new PointReversalResponse(
                saved.getId(),
                event.getId(),
                employee.getId(),
                adjustment,
                updatedPoints,
                saved.getReason(),
                saved.getReversedAt()
        );
    }
}
