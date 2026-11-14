package com.mohin.cricketpredict.controller;

import com.mohin.cricketpredict.dto.LoginRequest;
import com.mohin.cricketpredict.model.User;
import com.mohin.cricketpredict.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Login web address: POST /api/login (REST API with JSON, PDD 4.3)
@RestController
public class AuthController {

    @Autowired
    AuthService authService;

    @PostMapping("/api/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request, HttpSession session) {

        // ask the service to check the username and password from the JSON
        User user = authService.login(request.getUsername(), request.getPassword());

        // wrong username or password: 401 = not allowed
        if (user == null) {
            return ResponseEntity.status(401).body("Wrong username or password");
        }

        // remember who logged in, so they don't log in again on every page (PDD 1.2)
        session.setAttribute("userId", user.getId());
        return ResponseEntity.ok("Login successful: " + user.getUsername());
    }
}