package com.group3.learningcommonsproject.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the application's home page.
 */
@Controller
public class HomeController {

    /**
     * Displays the home page.
     *
     * @return the index template name
     */
    @GetMapping("/")
    public String home() {
        return "index";
    }
}