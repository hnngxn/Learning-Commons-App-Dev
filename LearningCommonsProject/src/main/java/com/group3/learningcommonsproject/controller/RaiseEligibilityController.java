package com.group3.learningcommonsproject.controller;

import com.group3.learningcommonsproject.dto.RaiseEligibilityResponse;
import com.group3.learningcommonsproject.service.RaiseEligibilityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Returns staff who meet the raise-point threshold without triggering email delivery. */
@RestController
@RequestMapping("/api/raise-eligibility")
public class RaiseEligibilityController {

    private final RaiseEligibilityService service;

    /**
     * @param service threshold lookup operation
     */
    public RaiseEligibilityController(RaiseEligibilityService service) {
        this.service = service;
    }

    /**
     * @return staff at or above 125 points, ordered by balance then identifier
     */
    @GetMapping
    public List<RaiseEligibilityResponse> getEligibleStaff() {
        return service.getEligibleStaff();
    }
}