package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.SemesterPointResetRequest.SemesterTerm;
import com.group3.learningcommonsproject.dto.SemesterResetForm;
import com.group3.learningcommonsproject.repository.ProgramRepository;
import com.group3.learningcommonsproject.service.SemesterPointResetService;
import com.group3.learningcommonsproject.service.SemesterResetPageService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Connects the reset roster, explicit dialog confirmation and saved reset receipt. */
@Controller
@RequestMapping("/admin/reset")
public class SemesterResetPageController {
    private final SemesterResetPageService pages;
    private final SemesterPointResetService resets;
    private final ProgramRepository programs;

    /**
     * @param pages read-only form and receipt snapshots
     * @param resets transactional reset operation
     * @param programs filter options
     */
    public SemesterResetPageController(SemesterResetPageService pages, SemesterPointResetService resets,
            ProgramRepository programs) {
        this.pages = pages;
        this.resets = resets;
        this.programs = programs;
    }

    /**
     * Restricts binding to the fields the roster actually edits.
     * @param binder form binder
     */
    @InitBinder("resetForm")
    public void bindForm(WebDataBinder binder) {
        binder.setAllowedFields("year", "term", "choices[*]");
    }

    /**
     * @param model page attributes
     * @return reset roster template
     */
    @GetMapping
    public String show(Model model) {
        var roster = pages.roster();
        model.addAttribute("resetForm", pages.newForm(roster));
        options(model, roster);
        return "semester-reset";
    }

    /**
     * Resets only explicitly continuing staff after confirmation; errors retain all choices.
     * @param form posted roster choices
     * @param binding conversion errors
     * @param confirmed whether the user pressed the dialog's final confirmation button
     * @param model page attributes on failure
     * @param response status on failure
     * @return receipt redirect or the roster with a validation message
     */
    @PostMapping
    public String reset(@ModelAttribute("resetForm") SemesterResetForm form, BindingResult binding,
            @RequestParam(defaultValue = "false") boolean confirmed, Model model,
            HttpServletResponse response) {
        try {
            if (binding.hasErrors()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid semester, year and staff status.");
            }
            if (!confirmed) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Review the roster and confirm the reset before saving.");
            }
            var saved = resets.reset(form.toRequest());
            return "redirect:/admin/reset/" + saved.resetId();
        } catch (ResponseStatusException error) {
            response.setStatus(error.getStatusCode().value());
            model.addAttribute("error", error.getReason());
            options(model, pages.roster());
            return "semester-reset";
        }
    }

    /**
     * Shows the immutable before/after audit values; refreshing never reapplies a reset.
     * @param id reset identifier
     * @param model page attributes
     * @return saved receipt template
     */
    @GetMapping("/{id}")
    public String receipt(@PathVariable Long id, Model model) {
        model.addAttribute("receipt", pages.receipt(id));
        return "semester-reset-result";
    }

    /**
     * @param model receives filter options and current recorded semester
     * @param roster detached full staff roster
     */
    private void options(Model model, java.util.List<SemesterResetPageService.RosterRow> roster) {
        model.addAttribute("roster", roster);
        model.addAttribute("terms", SemesterTerm.values());
        model.addAttribute("positions", roster.stream().flatMap(row -> row.positions().stream()).distinct().sorted().toList());
        model.addAttribute("programs", programs.findAll(org.springframework.data.domain.Sort.by("programName")));
        model.addAttribute("currentSemester", pages.currentSemester());
    }
}
