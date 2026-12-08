package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.PointEventDto;
import com.group3.learningcommonsproject.errorResponses.BadRequest;
import com.group3.learningcommonsproject.service.PointEventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Serves the Thymeleaf pages for viewing, creating, and editing point-event definitions.
 *
 * <p>Validation and persistence are delegated to {@link PointEventService}, which keeps the
 * page behavior consistent with the REST API.</p>
 */
@Controller
@RequestMapping("/admin/event-types")
public class PointEventPageController {

    private final PointEventService pointEventService;

    /**
     * Creates the page controller.
     *
     * @param pointEventService service that validates and manages point events
     */
    public PointEventPageController(PointEventService pointEventService) {
        this.pointEventService = pointEventService;
    }

    /**
     * Displays all event types.
     *
     * @param model view model populated with event definitions
     * @return the event-types template name
     */
    @GetMapping
    public String listEventTypes(Model model) {
        model.addAttribute("eventTypes", pointEventService.findAll());
        return "event-types";
    }

    /**
     * Displays an empty event form with the Bonus category selected.
     *
     * @param model view model populated with the form object
     * @return the event-type form template name
     */
    @GetMapping("/new")
    public String newEventTypeForm(Model model) {
        PointEventDto form = new PointEventDto();
        form.setEventType(PointEventService.BONUS);
        model.addAttribute("form", form);
        return "event-type-form";
    }

    /**
     * Displays an event form populated with the selected event.
     *
     * @param id identifier of the event to edit
     * @param model view model populated with the event
     * @return the event-type form template name
     */
    @GetMapping("/{id}/edit")
    public String editEventTypeForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", pointEventService.findById(id));
        return "event-type-form";
    }

    /**
     * Validates and creates or updates a point-event definition.
     * Returns to the form when binding or business validation fails.
     *
     * @param form submitted event details
     * @param bindingResult binding and conversion errors for the submitted form
     * @param model view model used to display form errors
     * @param redirectAttributes flash attributes used after a successful save
     * @return the form template on failure, or a redirect to the event list
     */
    @PostMapping("/save")
    public String saveEventType(@ModelAttribute("form") PointEventDto form, BindingResult bindingResult,
                                Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "Min and max points must be whole numbers.");
            return "event-type-form";
        }

        PointEventDto saved;
        try {
            saved = form.getId() == null
                    ? pointEventService.create(form)
                    : pointEventService.update(form.getId(), form);
        } catch (BadRequest e) {
            model.addAttribute("error", e.getMessage());
            return "event-type-form";
        }

        redirectAttributes.addFlashAttribute("message", "Saved " + saved.getEventName() + ".");
        return "redirect:/admin/event-types";
    }
}
