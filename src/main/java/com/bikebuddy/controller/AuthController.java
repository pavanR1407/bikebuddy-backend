package com.bikebuddy.controller;

import com.bikebuddy.entity.User;
import com.bikebuddy.repository.UserRepository;
import com.bikebuddy.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final OtpService otpService;
    private final UserRepository userRepository;

    public AuthController(OtpService otpService, UserRepository userRepository) {
        this.otpService     = otpService;
        this.userRepository = userRepository;
    }

    // POST /api/auth/check-phone — check if phone already registered
    @PostMapping("/check-phone")
    public ResponseEntity<?> checkPhone(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        if (phone == null || !phone.matches("[6-9]\\d{9}"))
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid phone number."));

        Optional<User> user = userRepository.findByPhone(phone);
        if (user.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "exists", true,
                "name",  user.get().getName() != null ? user.get().getName() : "",
                "email", user.get().getEmail() != null ? user.get().getEmail() : ""
            ));
        }
        return ResponseEntity.ok(Map.of("exists", false));
    }

    // POST /api/auth/send-otp
    // New user:      { name, phone, email }
    // Returning user: { phone } — name/email fetched from DB
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String name  = body.get("name");
        String email = body.get("email");

        if (phone == null || !phone.matches("[6-9]\\d{9}"))
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid phone number."));

        // Returning user — fetch details from DB
        Optional<User> existing = userRepository.findByPhone(phone);
        if (existing.isPresent() && (name == null || name.isBlank())) {
            name  = existing.get().getName();
            email = existing.get().getEmail();
        }

        if (name == null || name.isBlank())
            return ResponseEntity.badRequest().body(Map.of("message", "Name is required."));
        if (email == null || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email address."));

        try {
            otpService.sendOtp(name, phone, email);
            return ResponseEntity.ok(Map.of("message", "OTP sent to " + email));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("message", "Failed to send OTP: " + e.getMessage()));
        }
    }

    // POST /api/auth/verify-otp { email, otp }
    // Returns user's name so frontend can show "Welcome back, [name]"
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String otp   = body.get("otp");

        if (email == null || otp == null)
            return ResponseEntity.badRequest().body(Map.of("message", "Email and OTP required."));

        boolean valid = otpService.verifyOtp(email, otp);
        if (valid) {
            String name   = userRepository.findByEmail(email).map(User::getName).orElse("");
            String userId = userRepository.findByEmail(email).map(User::getUserId).orElse("");
            return ResponseEntity.ok(Map.of(
                "message", "Verified successfully.",
                "name",    name,
                "userId",  userId
            ));
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP."));
    }
}
