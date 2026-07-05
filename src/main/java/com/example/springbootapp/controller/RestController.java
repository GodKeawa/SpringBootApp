package com.example.springbootapp.controller;

import com.example.springbootapp.dto.UserDto;
import com.example.springbootapp.service.GreetingService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@org.springframework.web.bind.annotation.RestController
public class RestController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RestController.class);

    private final GreetingService greetingService;

    // Simple command interface and implementations to test instanceof/checkcast
    public interface Command {
        String execute();
    }
    public static class BasicCommand implements Command {
        public String execute() { return "basic"; }
    }
    public static class AdvancedCommand implements Command {
        public String execute() { return "advanced"; }
        public String specialAction() { return "special"; }
    }

    @Autowired
    public RestController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/hello")
    public String helloWorld() {
        log.info("Endpoint /hello was called");
        return greetingService.getHelloWorld();
    }

    @GetMapping("/greet")
    public String greet(@RequestParam(value = "name", defaultValue = "Guest") String name) {
        log.info("Endpoint /greet was called with name: {}", name);
        return greetingService.getGreeting(name);
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<String> getUserById(
            @PathVariable Long id,
            @RequestHeader Map<String, String> headers) {
        log.info("Endpoint /user/{} was called", id);
        headers.forEach((key, value) -> log.info(String.format("Header '%s' = %s", key, value)));
        return ResponseEntity.ok("User data for ID " + id + " would be retrieved here.");
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody UserDto userDto) {
        log.info("Endpoint /users was called to create a user: {}", userDto);
        UserDto createdUser = greetingService.createUser(userDto);
        return ResponseEntity.ok(createdUser);
    }

    @GetMapping("/feedback-demo")
    public String feedbackDemo(@RequestParam(value = "magic") int magic) {
        log.info("Endpoint /feedback-demo called with magic={}", magic);
        // This comparison should be captured by the agent
        if (magic == 888888) {
            return "You found the magic number 888888!";
        }
        return "Try again: " + magic;
    }

    @PostMapping("/feedback-nested")
    public String feedbackNested(@RequestBody UserDto user) {
        log.info("Endpoint /feedback-nested called with user={}", user);
        // Nested field comparisons
        if (user.getAge() == 77) {
             return "Nested magic age 77 found!";
        }
        if ("admin".equals(user.getName())) {
             return "Nested magic name admin found!";
        }
        return "Try nested again: " + user;
    }

    @GetMapping("/vulnerable")
    public String vulnerable(@RequestParam(value = "payload") String payload) {
        log.info("Endpoint /vulnerable called with payload={}", payload);
        
        // Trigger SQL Injection Oracle
        try {
            throw new java.sql.SQLSyntaxErrorException("Syntax error in SQL statement: " + payload);
        } catch (java.sql.SQLSyntaxErrorException e) {
            // Ignore
        }

        // Trigger File Read Oracle
        // The oracle checks if path contains "../magic"
        java.io.File file = new java.io.File(payload);
        
        return "Vulnerable endpoint executed with: " + payload;
    }

    @PostMapping("/feedback-collection")
    public String feedbackCollection(@RequestBody UserDto user) {
        log.info("Endpoint /feedback-collection called with user={}", user);

        // 1. Test List/Collection empty, size, and index access feedback
        List<String> roles = user.getRoles();
        if (roles != null) {
            if (!roles.isEmpty()) { // triggers COL_EMPTY size feedback
                if (roles.size() == 2) { // triggers COL_SIZE size feedback
                    String secondRole = roles.get(1); // triggers COL_GET list index access
                    if ("ADMIN".equals(secondRole)) {
                        log.info("Role ADMIN found at index 1!");
                    }
                }
            }
        }

        // 2. Test Map containsKey, get, and put feedback
        Map<String, String> preferences = user.getPreferences();
        if (preferences != null) {
            if (preferences.containsKey("theme")) { // triggers COL_CONTAINS
                String theme = preferences.get("theme"); // triggers COL_GET map access
                if ("dark".equals(theme)) {
                    log.info("Dark theme preference found!");
                }
            }
            preferences.put("lastActive", "now"); // triggers COL_PUT map access
        }

        // 3. Test Map reverse capture: if map is not tracked but key is,
        // we add all map keys to value feedback.
        // We'll query a small static config map using the user's name
        Map<String, String> configMap = new HashMap<>();
        configMap.put("systemUser", "sys");
        configMap.put("admin", "root");
        configMap.put("guest", "anonymous");

        String name = user.getName();
        if (configMap.containsKey(name)) { // triggers COL_CONTAINS and reverse capture!
            String roleMapping = configMap.get(name); // triggers COL_GET and reverse capture!
            return "Mapped config role: " + roleMapping;
        }

        return "Collection feedback tested";
    }

    private Command getCommand(String type) {
        if ("advanced".equalsIgnoreCase(type)) {
            return new AdvancedCommand();
        }
        return new BasicCommand();
    }

    @GetMapping("/feedback-types")
    public String feedbackTypes(
            @RequestParam(value = "ageStr", required = false) String ageStr,
            @RequestParam(value = "uuidStr", required = false) String uuidStr,
            @RequestParam(value = "dateStr", required = false) String dateStr,
            @RequestParam(value = "cmdType", required = false) String cmdType) {
        log.info("Endpoint /feedback-types called with ageStr={}, uuidStr={}, dateStr={}, cmdType={}",
                ageStr, uuidStr, dateStr, cmdType);

        StringBuilder results = new StringBuilder();

        // 1. Test Integer.parseInt() parsing feedback
        if (ageStr != null) {
            try {
                int age = Integer.parseInt(ageStr); // triggers TYPE_PARSE / fireTypeFeedback
                if (age == 42) {
                    results.append("Magic age 42 parsed; ");
                }
            } catch (NumberFormatException ignored) {}
        }

        // 2. Test UUID.fromString() parsing feedback
        if (uuidStr != null) {
            try {
                java.util.UUID uuid = java.util.UUID.fromString(uuidStr); // triggers TYPE_PARSE / fireTypeFeedback
                results.append("Valid UUID parsed: ").append(uuid).append("; ");
            } catch (IllegalArgumentException ignored) {}
        }

        // 3. Test LocalDate.parse() parsing feedback
        if (dateStr != null) {
            try {
                java.time.LocalDate date = java.time.LocalDate.parse(dateStr); // triggers TYPE_PARSE / fireTypeFeedback
                if (date.getYear() == 2026) {
                    results.append("Year 2026 parsed: ").append(date).append("; ");
                }
            } catch (java.time.format.DateTimeParseException ignored) {}
        }

        // 4. Test instanceof and checkcast (TypeCast) bytecode-level feedback
        if (cmdType != null) {
            Command cmd = getCommand(cmdType);
            if (cmd instanceof AdvancedCommand) { // triggers TYPE_INSTANCEOF via instanceof instruction
                AdvancedCommand adv = (AdvancedCommand) cmd; // triggers TYPE_CAST via checkcast instruction
                results.append("Advanced command special action: ").append(adv.specialAction()).append("; ");
            } else {
                results.append("Basic command executed: ").append(cmd.execute()).append("; ");
            }
        }

        return results.length() > 0 ? results.toString() : "No types matched.";
    }
}
