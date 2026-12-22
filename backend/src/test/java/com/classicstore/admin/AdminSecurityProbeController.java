package com.classicstore.admin;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminSecurityProbeController {
    @GetMapping("/api/v1/admin/__test/security-probe")
    public String probe() {
        return "admin-security-ok";
    }
}
