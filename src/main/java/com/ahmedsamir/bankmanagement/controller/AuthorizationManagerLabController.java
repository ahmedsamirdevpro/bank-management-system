package com.ahmedsamir.bankmanagement.controller;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lab/manager")
public class AuthorizationManagerLabController {

    @GetMapping("/read")
    public String read() {
        return "Custom AuthorizationManager: READ allowed";
    }

    @PostMapping("/write")
    public String create() {
        return "Custom AuthorizationManager: WRITE allowed";
    }

    @PutMapping("/write")
    public String update() {
        return "Custom AuthorizationManager: UPDATE allowed";
    }

    @PatchMapping("/write")
    public String partialUpdate() {
        return "Custom AuthorizationManager: PATCH allowed";
    }

    @DeleteMapping("/delete")
    public String delete() {
        return "Custom AuthorizationManager: DELETE allowed";
    }
}
