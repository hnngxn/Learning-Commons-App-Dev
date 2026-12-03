package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.EventSubmissionRequest;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import com.group3.learningcommonsproject.repository.PointEventRepository;
import com.group3.learningcommonsproject.service.EventSubmissionService;
import com.group3.learningcommonsproject.service.PointCalculationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Serves the entry form, read-only review and session-bound submission flow. */
@Controller
public class EventEntryController {

    private final StaffInfoRepository staff;
    private final PointEventRepository pointEvents;
    private final PointCalculationService calculator;
    private final EventSubmissionService submissionService;

    /**
     * @param staff current staff roster
     * @param pointEvents selectable event definitions
     * @param calculator signed adjustment validator
     * @param submissionService transactional entry persistence
     */
    public EventEntryController(
            StaffInfoRepository staff,
            PointEventRepository pointEvents,
            PointCalculationService calculator,
            EventSubmissionService submissionService
    ) {
        this.staff = staff;
        this.pointEvents = pointEvents;
        this.calculator = calculator;
        this.submissionService = submissionService;
    }

    /**
     * Session-bound reviewed request and its unique submission token.
     *
     * @param request validated entry values
     * @param token UUID authorizing submission of this review
     */
    public record SubmissionDraft(
            EventSubmissionRequest request,
            String token
    ) {
    }

    /**
     * Session reference used to redirect a repeated completed submission.
     *
     * @param token completed draft token
     * @param eventLogId saved receipt identifier
     */
    public record CompletedSubmission(
            String token,
            Long eventLogId
    ) {
    }

    /**
     * Shows active event options and optionally preselects the previous staff member.
     * @param staffId optional preselected staff identifier
     * @param model form options
     * @return entry form template
     */
    @GetMapping("/entries/new")
    public String newEntry(
            @RequestParam(name = "staff", required = false) Long staffId,
            Model model
    ) {
        loadOptions(model);
        model.addAttribute("selectedStaffId", staffId);

        return "entry-form";
    }

    /**
     * Validates entered details and stores a session draft without changing any balance.
     * @param staffId selected staff identifier
     * @param pointEventId selected active event identifier
     * @param points positive entered magnitude
     * @param eventDate event date
     * @param comments required explanation for infractions, optional for bonuses
     * @param enteredBy person recording the entry
     * @param enteredByEmail email of the person recording the entry
     * @param session browser session holding the review draft
     * @param model calculated review attributes
     * @return review template
     */
    @PostMapping("/entries/review")
    public String review(
            @RequestParam("staffId") Long staffId,
            @RequestParam("pointEventId") Long pointEventId,
            @RequestParam("points") Integer points,
            @RequestParam("eventDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
            @RequestParam(name = "comments", defaultValue = "") String comments,
            @RequestParam("enteredBy") String enteredBy,
            @RequestParam("enteredByEmail") String enteredByEmail,
            HttpSession session,
            Model model
    ) {
        if (staffId <= 0 || pointEventId <= 0
                || enteredBy.isBlank() || enteredBy.length() > 255 ||
                !isValidEmail(enteredByEmail) || comments.length() > 255)  {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Provide valid staff, event, entered-by name, and details."
            );
        }

        if (!isValidEmail(enteredByEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid submitter email address."
            );
        }

        var employee = staff.findById(staffId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Staff member not found."
                ));

        var event = pointEvents.findById(pointEventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Point event not found."
                ));

        // Deactivation may happen after a user opens the form or reviews a draft.
        if (!event.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This point event is inactive.");
        }

        if ("Infraction".equalsIgnoreCase(event.getEventType())
                && comments.isBlank()) {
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

        int applied = calculator.calculatePointsApplied(event, points);
        int projectedBalance;

        try {
            projectedBalance = Math.addExact(
                    employee.getCurrentPoints(), applied
            );
        } catch (ArithmeticException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The resulting balance is out of range."
            );
        }

        var request = new EventSubmissionRequest(
                staffId,
                pointEventId,
                points,
                eventDate,
                comments.strip(),
                enteredBy.strip(),
                enteredByEmail.strip()
        );

        var draft = new SubmissionDraft(
                request,
                UUID.randomUUID().toString()
        );

        synchronized (session) {
            session.setAttribute("submissionDraft", draft);
        }

        model.addAttribute("draft", draft);
        model.addAttribute("staffName", employee.getFullName());
        model.addAttribute("position", employee.getPosition1());
        model.addAttribute("supervisor", employee.getSupervisor1());
        model.addAttribute("eventName", event.getEventName());
        model.addAttribute("eventType", event.getEventType());
        model.addAttribute("pointsApplied", applied);
        model.addAttribute("currentBalance", employee.getCurrentPoints());
        model.addAttribute("projectedBalance", projectedBalance);

        return "entry-review";
    }

    /**
     * Restores the draft values for editing; an expired draft returns to a new form.
     * @param session browser session holding the review draft
     * @param model preserved form values and options
     * @return form template or new-entry redirect
     */
    @GetMapping("/entries/edit")
    public String edit(HttpSession session, Model model) {
        var draft = (SubmissionDraft)
                session.getAttribute("submissionDraft");

        if (draft == null) {
            return "redirect:/entries/new";
        }

        loadOptions(model);
        model.addAttribute("selectedStaffId", draft.request().staffId());
        model.addAttribute("form", draft.request());

        return "entry-form";
    }

    /**
     * Submits only the current session draft and redirects repeated completed tokens to their receipt.
     * @param token UUID belonging to the reviewed draft
     * @param session browser session holding draft and completion references
     * @return saved receipt redirect
     */
    @PostMapping("/entries")
    public String submit(
            @RequestParam("token") String token,
            HttpSession session
    ) {
        synchronized (session) {
            var completed = (CompletedSubmission)
                    session.getAttribute("completedSubmission");

            if (completed != null
                    && Objects.equals(completed.token(), token)) {
                return "redirect:/entries/" + completed.eventLogId();
            }

            var draft = (SubmissionDraft)
                    session.getAttribute("submissionDraft");

            if (draft == null || !Objects.equals(draft.token(), token)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This review has expired. Please review your entry again."
                );
            }

            Long id = submissionService.submit(draft.request(), token);

            session.setAttribute(
                    "completedSubmission",
                    new CompletedSubmission(token, id)
            );
            session.removeAttribute("submissionDraft");

            return "redirect:/entries/" + id;
        }
    }

    /**
     * Validates the format of a submitter's email address.
     * Rejects null, blank, or excessively long values and checks that the
     * address contains a single valid email address.
     *
     * @param value the email address entered by the submitter
     * @return true if the email address has a valid format; false otherwise
     */
    private boolean isValidEmail(String value) {
        if (value == null || value.isBlank() || value.strip().length() > 254) {
            return false;
        }

        try {
            var address = new jakarta.mail.internet.InternetAddress(value.strip());
            address.validate();
            return true;
        } catch (jakarta.mail.internet.AddressException exception) {
            return false;
        }
    }

    /**
     * @param model receives staff and active event options
     */
    private void loadOptions(Model model) {
        model.addAttribute(
                "staffMembers",
                staff.findAll(Sort.by("fullName", "id"))
        );
        model.addAttribute(
                "pointEvents",
                pointEvents.findByActiveTrue(Sort.by("eventType", "eventName"))
        );
    }
}