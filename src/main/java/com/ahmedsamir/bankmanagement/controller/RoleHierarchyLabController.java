package com.ahmedsamir.bankmanagement.controller;

import com.ahmedsamir.bankmanagement.service.RoleHierarchyLabService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lab/hierarchy")
public class RoleHierarchyLabController {

    private final RoleHierarchyLabService service;

    public RoleHierarchyLabController(
            RoleHierarchyLabService service) {
        this.service = service;
    }

    @GetMapping("/teller")
    public String tellerAccess() {
        return service.tellerAccess();
    }

    @GetMapping("/viewer")
    public String viewerAccess() {
        return service.viewerAccess();
    }
}
