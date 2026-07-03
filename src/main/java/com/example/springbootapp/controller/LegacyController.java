package com.example.springbootapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegacyController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(LegacyController.class);

    @GetMapping("/home")
    public String home() {
        log.info("LegacyController /home was called, redirecting...");
        return "redirect:/hello";
    }
}
