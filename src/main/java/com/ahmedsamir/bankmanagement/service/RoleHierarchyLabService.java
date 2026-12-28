package com.ahmedsamir.bankmanagement.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class RoleHierarchyLabService {

    @PreAuthorize("hasRole('TELLER')")
    public String tellerAccess() {
        return "TELLER role or higher is allowed";
    }

    @PreAuthorize("hasRole('VIEWER')")
    public String viewerAccess() {
        return "VIEWER role or higher is allowed";
    }
}
