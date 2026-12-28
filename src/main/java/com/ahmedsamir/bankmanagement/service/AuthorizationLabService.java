package com.ahmedsamir.bankmanagement.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.stereotype.Service;

@Service
public class AuthorizationLabService {

    @PreAuthorize("hasAuthority('READ')")
    public String preAuthorizeDemo() {
        return "Access granted: READ authority";
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String adminOnly() {
        return "Access granted: ADMIN role";
    }

    @PreAuthorize("hasAuthority('WRITE')")
    public String writeDemo(String message) {
        return "Saved message: " + message;
    }

    @PreAuthorize("hasAuthority('WRITE')")
    @PreFilter("filterObject.startsWith(authentication.name + ':')")
    public List<String> preFilterDemo(List<String> records) {
        return records;
    }

    @PreAuthorize("hasAuthority('READ')")
    @PostAuthorize("returnObject == authentication.name or hasRole('ADMIN')")
    public String postAuthorizeDemo(String username) {
        return username;
    }

    @PreAuthorize("hasAuthority('READ')")
    @PostFilter("filterObject.startsWith(authentication.name + ':')")
    public List<String> postFilterDemo() {
        return new ArrayList<>(List.of(
                "admin:statement",
                "teller:statement",
                "viewer:statement"
        ));
    }
    @PreAuthorize("@authorizationHelper.canReadOwner(#p0)")
    public String customAuthorizationDemo(String owner) {
        return "Sensitive data belonging to: " + owner;
    }
}