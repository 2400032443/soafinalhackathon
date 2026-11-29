package com.healthcare.eureka.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @GetMapping("/profile")
    public Map<String, String> getProfile() {
        return Map.of(
            "message", "JWT authentication successful",
            "access", "USER"
        );
    }
}
