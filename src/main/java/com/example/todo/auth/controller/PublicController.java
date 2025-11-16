package com.example.todo.auth.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/public")
public class PublicController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "OK", "service", "Todo Resource Server");
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of(
                "name", "Todo REST API",
                "version", "1.0.0",
                "description", "Protected Todo Resource Server"
        );
    }
}
