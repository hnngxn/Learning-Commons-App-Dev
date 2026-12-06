package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.service.PointReversalService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletResponse;

/** Serves the reversal preview and confirmed form submission for an existing entry. */
@Controller
@RequestMapping("/admin/reverse")
public class PointReversalPageController {
    private final PointReversalService reversals;

    /** @param reversals transactional reversal operations */
    public PointReversalPageController(PointReversalService reversals) {
        this.reversals = reversals;
    }

    /**
     * Shows the original entry, offset and current estimated balance without writing data.
     * @param reference numeric ID or PE-prefixed record reference
     * @param model page attributes
     * @return reversal template
     */
    @GetMapping("/{reference}")
    public String show(@PathVariable String reference, Model model) {
        model.addAttribute("preview", reversals.preview(parseId(reference)));
        return "point-reversal";
    }

    /**
     * Applies one offset and redirects to the saved state; errors retain the typed reason.
     * @param reference numeric ID or PE-prefixed record reference
     * @param reason explanation supplied by the user
     * @param model page attributes on failure
     * @param response response status on failure
     * @param redirect success feedback after redirect
     * @return saved-state redirect or reversal template
     */
    @PostMapping("/{reference}")
    public String reverse(@PathVariable String reference,
            @RequestParam(defaultValue = "") String reason, Model model,
            HttpServletResponse response, RedirectAttributes redirect) {
        Long id = parseId(reference);
        try {
            reversals.reverse(id, reason);
            redirect.addFlashAttribute("success", "Entry reversed. The original entry and audit history are preserved.");
            return "redirect:/admin/reverse/" + id;
        } catch (ResponseStatusException error) {
            response.setStatus(error.getStatusCode().value());
            model.addAttribute("error", error.getReason());
            model.addAttribute("reason", reason);
            model.addAttribute("preview", reversals.preview(id));
            return "point-reversal";
        }
    }

    /**
     * @param reference numeric or PE-prefixed entry reference
     * @return positive database identifier
     */
    private Long parseId(String reference) {
        try {
            String value = reference.startsWith("PE-") ? reference.substring(3) : reference;
            long id = Long.parseLong(value);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Invalid references use the same controlled response as nonpositive IDs.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a valid entry reference.");
    }
}
