package com.prepvault.controller;

import com.prepvault.dto.AuthRequest;
import com.prepvault.dto.AuthResponse;
import com.prepvault.model.User;
import com.prepvault.service.JwtUtil;
import com.prepvault.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest req) {
        if (userService.findByEmail(req.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        User u = userService.register(req.getEmail(), req.getPassword(), req.getName());
        String token = jwtUtil.generateToken(u.getEmail(), u.getId());
        return ResponseEntity.ok(new AuthResponse(token, u.getEmail(), u.getName()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        Optional<User> ou = userService.findByEmail(req.getEmail());
        if (ou.isEmpty() || !userService.checkPassword(ou.get(), req.getPassword())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }
        User u = ou.get();
        String token = jwtUtil.generateToken(u.getEmail(), u.getId());
        return ResponseEntity.ok(new AuthResponse(token, u.getEmail(), u.getName()));
    }
}
