package com.example.springbootapp.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class LegacyController {

    @GetMapping("/home")
    public String home() {
        log.info("LegacyController /home was called, redirecting...");
        return "redirect:/hello";
    }
}
