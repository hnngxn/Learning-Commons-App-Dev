package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.DashboardRowDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.group3.learningcommonsproject.repository.StaffInfoRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Renders the staff eligibility dashboard with optional name, position, and status filters.
 */
@Controller
@RequestMapping("/admin/dashboard")
public class EligibilityDashboardController {

    private static final List<String> STATUSES =
            List.of("Raise eligible", "Good standing", "Probation", "Termination");

    private final StaffInfoRepository staffInfoRepository;

    /**
     * Creates the dashboard controller.
     *
     * @param staffInfoRepository repository used to load staff records
     */
    public EligibilityDashboardController(StaffInfoRepository staffInfoRepository) {
        this.staffInfoRepository = staffInfoRepository;
    }

    /**
     * Builds the staff eligibility dashboard by filtering and sorting staff records,
     * calculating eligibility-status counts, and preparing available filter options.
     *
     * @param name optional case-insensitive name filter
     * @param position optional position filter
     * @param status optional eligibility-status filter
     * @param model view model populated with dashboard rows, summary counts, and filter options
     * @return the eligibility dashboard template name
     */
    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "") String name,
                            @RequestParam(defaultValue = "") String position,
                            @RequestParam(defaultValue = "") String status,
                            Model model) {

        List<DashboardRowDto> allStaff = staffInfoRepository.findAll().stream()
                .map(s -> new DashboardRowDto(s.getId(), s.getFullName(),
                        s.getPosition1(), s.getSupervisor1(),
                        s.getPosition2(), s.getSupervisor2(),
                        s.getCurrentPoints() == null ? 0 : s.getCurrentPoints()))
                .toList();

        List<DashboardRowDto> rows = allStaff.stream()
                .filter(r -> name.isBlank() || r.getFullName().toLowerCase().contains(name.trim().toLowerCase()))
                .filter(r -> position.isBlank() || position.equals(r.getPosition1()) || position.equals(r.getPosition2()))
                .filter(r -> status.isBlank() || status.equals(r.getStatus()))
                .sorted(Comparator.comparingInt(DashboardRowDto::getCurrentPoints).reversed())
                .toList();

        List<String> positions = allStaff.stream()
                .flatMap(r -> Stream.of(r.getPosition1(), r.getPosition2()))
                .filter(p -> p != null && !p.isBlank())
                .distinct()
                .sorted()
                .toList();

        Map<String, Long> counts = allStaff.stream()
                .collect(Collectors.groupingBy(DashboardRowDto::getStatus, Collectors.counting()));

        model.addAttribute("rows", rows);
        model.addAttribute("totalStaff", allStaff.size());
        model.addAttribute("counts", counts);
        model.addAttribute("statuses", STATUSES);
        model.addAttribute("positions", positions);
        model.addAttribute("name", name);
        model.addAttribute("position", position);
        model.addAttribute("status", status);
        return "eligibility-dashboard";
    }
}