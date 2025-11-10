package com.example.auth_service.controller;

import com.example.auth_service.dto.*;
import com.example.auth_service.model.BlackListedToken;
import com.example.auth_service.model.User;
import com.example.auth_service.repository.JwtBlacklistRepository;
import com.example.auth_service.security.JwtUtil;
import com.example.auth_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {


    private final UserService userService;

    private final JwtUtil jwtUtil;

    private  final AuthenticationManager authenticationManager;

    private final JwtBlacklistRepository blacklistRepo;


    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            User created = userService.registerUser(req);
            Map<String, String> response = new HashMap<>();
            response.put("message", "User created successfully: " + created.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );
            UserDetails ud = (UserDetails) auth.getPrincipal();
            // determine role
            String role = ud.getAuthorities().stream().findFirst().get().getAuthority();

            String token = jwtUtil.generateToken(ud.getUsername(), role);
            AuthResponce resp = new AuthResponce(token, ud.getUsername(), role);
            return ResponseEntity.ok(resp);
        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    // Optional: endpoint to validate token
    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body("Missing Bearer token");
        }
        String token = authHeader.substring(7);
        boolean valid = jwtUtil.validateToken(token);
        if (!valid) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
        String username = jwtUtil.getUsernameFromToken(token);
        String role = jwtUtil.getRoleFromToken(token);
        return ResponseEntity.ok(new AuthResponce(token, username, role));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        blacklistRepo.save(new BlackListedToken(token, new Date()));
        return ResponseEntity.ok("Logged out successfully");
    }

    // ========== New Forgot Password APIs ==========

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        boolean sent = userService.generateAndSendOtp(email);
        if (sent) {
            return ResponseEntity.ok("OTP sent successfully to " + email);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Email not found");
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVarificationRequest request) {
        boolean valid = userService.verifyOtp(request.getEmail(), request.getOtp());
        if (valid) {
            return ResponseEntity.ok("OTP verified successfully");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired OTP");
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        boolean updated = userService.updatePassword(request.getEmail(), request.getNewPassword());
        if (updated) {
            return ResponseEntity.ok("Password updated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to update password");
        }
    }

}
