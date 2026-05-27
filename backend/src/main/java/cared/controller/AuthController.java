package cared.controller;

import cared.dto.*;
import cared.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/send-otp")
public ResponseEntity<?> sendOtp(@RequestParam String email) {
    return ResponseEntity.ok(authService.sendOtp(email));
}

@PostMapping("/verify-otp")
public ResponseEntity<?> verifyOtp(
        @RequestParam String email,
        @RequestParam String otp) {
    return ResponseEntity.ok(authService.verifyOtp(email, otp));
}
}