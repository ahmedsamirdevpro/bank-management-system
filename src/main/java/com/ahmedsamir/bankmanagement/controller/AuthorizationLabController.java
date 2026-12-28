package com.ahmedsamir.bankmanagement.controller;

import java.util.List;

import com.ahmedsamir.bankmanagement.service.AuthorizationLabService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lab")
public class AuthorizationLabController {

    private final AuthorizationLabService service;

    public AuthorizationLabController(AuthorizationLabService service) {
        this.service = service;
    }

    @GetMapping("/public")
    public String publicEndpoint() {
        return "Public endpoint";
    }

    @GetMapping("/admin")
    public String adminEndpoint() {
        return service.adminOnly();
    }

    @GetMapping("/pre-authorize")
    public String preAuthorizeEndpoint() {
        return service.preAuthorizeDemo();
    }

    @PostMapping("/write")
    public String writeEndpoint(@RequestBody MessageRequest request) {
        return service.writeDemo(request.message());
    }

    @PostMapping("/pre-filter")
    public List<String> preFilterEndpoint(@RequestBody List<String> records) {
        return service.preFilterDemo(records);
    }

    @GetMapping("/post-authorize/{username}")
    public String postAuthorizeEndpoint(@PathVariable String username) {
        return service.postAuthorizeDemo(username);
    }

    @GetMapping("/post-filter")
    public List<String> postFilterEndpoint() {
        return service.postFilterDemo();
    }

    @GetMapping("/custom/{owner}")
    public String customAuthorizationEndpoint(@PathVariable String owner) {
        return service.customAuthorizationDemo(owner);
    }

    public record MessageRequest(String message) {
    }
}