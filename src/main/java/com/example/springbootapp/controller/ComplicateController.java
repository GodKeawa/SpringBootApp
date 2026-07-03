package com.example.springbootapp.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@org.springframework.web.bind.annotation.RestController
public class ComplicateController {

    @PostMapping(
            value = "/api/v1/data/{category:[a-z]+}",
            params = {"token", "!debug"},
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public Map<String, Object> handle(
            @PathVariable("category") String category,
            @RequestBody Map<String, Object> body) {
        Map<String, Object> map = new HashMap<>();
        map.put("status", "success");
        map.put("receivedCategory", category);
        map.put("receivedData", body);
        map.put("message", "Hello World!");

        return map;
    }
}
