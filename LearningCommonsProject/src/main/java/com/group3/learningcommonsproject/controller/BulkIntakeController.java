package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.entity.StaffInfo;
import com.group3.learningcommonsproject.repository.PointEventRepository;
import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;
import com.group3.learningcommonsproject.service.BulkIntakeService;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Bulk intake page: apply one point event to many staff members at once.
 * The top filters narrow the staff table, then the checked staff all get the same entry.
 */
@Controller
@RequestMapping("/admin/bulk")
public class BulkIntakeController {

    private final BulkIntakeService bulkIntakeService;
    private final PointEventRepository pointEventRepository;
    private final StaffInfoRepository staffInfoRepository;
    private final ProgramRepository programRepository;

    public BulkIntakeController(BulkIntakeService bulkIntakeService,
                                PointEventRepository pointEventRepository,
                                StaffInfoRepository staffInfoRepository,
                                ProgramRepository programRepository) {
        this.bulkIntakeService = bulkIntakeService;
        this.pointEventRepository = pointEventRepository;
        this.staffInfoRepository = staffInfoRepository;
        this.programRepository = programRepository;
    }

    /**
     * Shows the bulk intake form with the staff table filtered by program, position and name.
     *
     * @param program  program id to filter by, or null for all
     * @param position position to filter by, or blank for all
     * @param name     part of a staff name to search for, or blank for all
     * @param model    view model
     * @return the bulk intake template
     */
    @GetMapping
    public String showForm(@RequestParam(required = false) Long program,
                           @RequestParam(required = false) String position,
                           @RequestParam(required = false) String name,
                           Model model) {
        loadOptions(model, program, position, name);
        model.addAttribute("selectedIds", List.of());
        return "bulk-intake";
    }

    /**
     * Saves the same point entry for every checked staff member.
     * If anything is wrong, nothing is saved and the form comes back with an error.
     *
     * @return redirect back to the form on success, or the form with an error
     */
    @PostMapping
    public String submit(@RequestParam(required = false) List<Long> staffIds,
                         @RequestParam(required = false) Long pointEventId,
                         @RequestParam(required = false) Integer points,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate eventDate,
                         @RequestParam(defaultValue = "") String comments,
                         @RequestParam(defaultValue = "") String enteredBy,
                         Model model,
                         RedirectAttributes redirect) {
        try {
            int saved = bulkIntakeService.submitForAll(staffIds, pointEventId, points, eventDate, comments, enteredBy);
            redirect.addFlashAttribute("message", "Saved " + saved + " entries.");
            return "redirect:/admin/bulk";
        } catch (ResponseStatusException e) {
            loadOptions(model, null, null, null);
            model.addAttribute("error", e.getReason());
            model.addAttribute("selectedIds", staffIds == null ? List.of() : staffIds);
            model.addAttribute("pointEventId", pointEventId);
            model.addAttribute("points", points);
            model.addAttribute("eventDate", eventDate);
            model.addAttribute("comments", comments);
            model.addAttribute("enteredBy", enteredBy);
            return "bulk-intake";
        }
    }

    private void loadOptions(Model model, Long program, String position, String name) {
        List<StaffInfo> allStaff = staffInfoRepository.findAll(Sort.by("fullName"));

        List<String> positions = allStaff.stream()
                .flatMap(s -> Stream.of(s.getPosition1(), s.getPosition2()))
                .filter(p -> p != null && !p.isBlank())
                .distinct()
                .sorted()
                .toList();

        List<StaffInfo> staff = allStaff.stream()
                .filter(s -> program == null
                        || s.getPrograms().stream().anyMatch(p -> Objects.equals(p.getId(), program)))
                .filter(s -> position == null || position.isBlank()
                        || position.equals(s.getPosition1()) || position.equals(s.getPosition2()))
                .filter(s -> name == null || name.isBlank()
                        || s.getFullName().toLowerCase().contains(name.trim().toLowerCase()))
                .toList();

        model.addAttribute("staff", staff);
        model.addAttribute("positions", positions);
        model.addAttribute("programs", programRepository.findAll(Sort.by("programName")));
        model.addAttribute("events", pointEventRepository.findByActiveTrue(Sort.by("eventType", "eventName")));
        model.addAttribute("program", program);
        model.addAttribute("position", position);
        model.addAttribute("name", name);
    }
}