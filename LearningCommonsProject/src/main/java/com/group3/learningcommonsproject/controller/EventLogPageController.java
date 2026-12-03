package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.service.EventLogService;
import org.springframework.stereotype.Controller;
import com.group3.learningcommonsproject.repository.PointReversalRepository;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import com.group3.learningcommonsproject.repository.PointEventRepository;

/** Event-history page from PR #72, extended with reversal navigation and audit rows. */
@Controller
public class EventLogPageController {

    private final EventLogService eventLogService;

    private final PointReversalRepository reversals;

    private final StaffInfoRepository staffInfoRepository;

    private final PointEventRepository pointEventRepository;

    /**
     * @param eventLogService ordered event history
     * @param reversals saved reversal audit records
     * @param staffInfoRepository used to show staff names instead of IDs
     * @param pointEventRepository used to show event names instead of IDs
     */
    public EventLogPageController(EventLogService eventLogService, PointReversalRepository reversals,
                                  StaffInfoRepository staffInfoRepository, PointEventRepository pointEventRepository) {
        this.eventLogService = eventLogService;
        this.reversals = reversals;
        this.staffInfoRepository = staffInfoRepository;
        this.pointEventRepository = pointEventRepository;
    }

    /**
     * @param model page attributes
     * @return history template with original entries and any saved offsets
     */
    @GetMapping("/history")
    public String showEventHistory(Model model) {
        model.addAttribute("eventLogs", eventLogService.getAllEventLogs());
        var saved = reversals.findAll().stream().collect(java.util.stream.Collectors.toMap(
                row -> row.getEventLog().getId(),
                row -> new ReversalRow(row.getPointsAdjustment(), row.getReason(), row.getReversedAt())));
        model.addAttribute("reversals", saved);
        model.addAttribute("staffNames", staffInfoRepository.findAll().stream().collect(
                java.util.stream.Collectors.toMap(s -> s.getId(), s -> s.getFullName())));
        model.addAttribute("eventNames", pointEventRepository.findAll().stream().collect(
                java.util.stream.Collectors.toMap(e -> e.getId(), e -> e.getEventName())));
        return "event-history";
    }
    /**
     * Saved offset details displayed beside their original event.
     * @param points signed reversal adjustment
     * @param reason saved explanation
     * @param reversedAt audit creation time
     */
    public record ReversalRow(int points, String reason, java.time.Instant reversedAt) { }
}
