package com.ahmedsamir.bankmanagement.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo")
public class SecurityDemoController {

    @GetMapping("/basic")
    public Map<String, String> basic(Authentication authentication) {
        return Map.of("message", "Basic authentication successful", "username", authentication.getName());
    }

    @GetMapping("/api-key")
    public Map<String, String> apiKey(Authentication authentication) {
        return Map.of("message", "API Key authentication successful", "client", authentication.getName());
    }

    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "This endpoint is public");
    }
}