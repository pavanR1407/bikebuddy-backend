package com.bikebuddy.controller;

import com.bikebuddy.entity.User;
import com.bikebuddy.repository.UserRepository;
import com.bikebuddy.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
@CrossOrigin(origins = "http://localhost:5173")
public class ProfileController {

    private final UserRepository userRepository;
    private final OtpService     otpService;

    public ProfileController(UserRepository userRepository, OtpService otpService) {
        this.userRepository = userRepository;
        this.otpService     = otpService;
    }

    // GET /api/profile/{phone}
    @GetMapping("/{phone}")
    public ResponseEntity<?> getProfile(@PathVariable String phone) {
        return userRepository.findByPhone(phone)
                .map(u -> {
                    Map<String, Object> res = new HashMap<>();
                    res.put("userId",           u.getUserId() != null ? u.getUserId() : "");
                    res.put("bookingUserId",     u.getBookingUserId() != null ? u.getBookingUserId() : "");
                    res.put("riderUserId",       u.getRiderUserId() != null ? u.getRiderUserId() : "");
                    res.put("name",             u.getName() != null ? u.getName() : "");
                    res.put("phone",            u.getPhone());
                    res.put("email",            u.getEmail() != null ? u.getEmail() : "");
                    res.put("profilePhoto",     u.getProfilePhoto() != null ? u.getProfilePhoto() : "");
                    res.put("preferredVehicle", u.getPreferredVehicle() != null ? u.getPreferredVehicle() : "");
                    return ResponseEntity.ok(res);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/profile/{phone}/init-booking
    // First call: generates bookingUserId, returns isNew=true
    // Subsequent calls: returns existing bookingUserId, isNew=false
    @PostMapping("/{phone}/init-booking")
    public ResponseEntity<?> initBooking(@PathVariable String phone) {
        return userRepository.findByPhone(phone).map(u -> {
            boolean isNew = (u.getBookingUserId() == null || u.getBookingUserId().isBlank());
            if (isNew) {
                u.setBookingUserId("BB-BOOK-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
                userRepository.save(u);
            }
            return ResponseEntity.ok(Map.of(
                "bookingUserId", u.getBookingUserId(),
                "isNew", isNew,
                "name", u.getName() != null ? u.getName() : "",
                "preferredVehicle", u.getPreferredVehicle() != null ? u.getPreferredVehicle() : ""
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // POST /api/profile/{phone}/init-offering
    // First call: generates riderUserId, returns isNew=true
    // Subsequent calls: returns existing riderUserId, isNew=false
    @PostMapping("/{phone}/init-offering")
    public ResponseEntity<?> initOffering(@PathVariable String phone) {
        return userRepository.findByPhone(phone).map(u -> {
            boolean isNew = (u.getRiderUserId() == null || u.getRiderUserId().isBlank());
            if (isNew) {
                u.setRiderUserId("BB-RIDE-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase());
                userRepository.save(u);
            }
            return ResponseEntity.ok(Map.of(
                "riderUserId", u.getRiderUserId(),
                "isNew", isNew,
                "name", u.getName() != null ? u.getName() : ""
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    // PATCH /api/profile/{phone}/name
    @PatchMapping("/{phone}/name")
    public ResponseEntity<?> updateName(@PathVariable String phone, @RequestBody Map<String, String> body) {
        return userRepository.findByPhone(phone).map(u -> {
            u.setName(body.getOrDefault("name", u.getName()));
            userRepository.save(u);
            return ResponseEntity.ok(Map.of("message", "Name updated."));
        }).orElse(ResponseEntity.notFound().build());
    }

    // PATCH /api/profile/{phone}/photo
    @PatchMapping("/{phone}/photo")
    public ResponseEntity<?> updatePhoto(@PathVariable String phone, @RequestBody Map<String, String> body) {
        return userRepository.findByPhone(phone).map(u -> {
            u.setProfilePhoto(body.getOrDefault("profilePhoto", ""));
            userRepository.save(u);
            return ResponseEntity.ok(Map.of("message", "Photo updated."));
        }).orElse(ResponseEntity.notFound().build());
    }

    // PATCH /api/profile/{phone}/vehicle
    @PatchMapping("/{phone}/vehicle")
    public ResponseEntity<?> updateVehicle(@PathVariable String phone, @RequestBody Map<String, String> body) {
        return userRepository.findByPhone(phone).map(u -> {
            u.setPreferredVehicle(body.getOrDefault("preferredVehicle", ""));
            userRepository.save(u);
            return ResponseEntity.ok(Map.of("message", "Vehicle preference updated."));
        }).orElse(ResponseEntity.notFound().build());
    }

    // POST /api/profile/{phone}/request-phone-change — sends OTP to current email for phone change
    @PostMapping("/{phone}/request-phone-change")
    public ResponseEntity<?> requestPhoneChange(@PathVariable String phone, @RequestBody Map<String, String> body) {
        String newPhone = body.get("newPhone");
        if (newPhone == null || !newPhone.matches("[6-9]\\d{9}"))
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid phone number."));
        Optional<User> user = userRepository.findByPhone(phone);
        if (user.isEmpty()) return ResponseEntity.notFound().build();
        try {
            // Send OTP to existing email for verification
            otpService.sendOtp(user.get().getName(), phone, user.get().getEmail());
            return ResponseEntity.ok(Map.of("message", "OTP sent to " + user.get().getEmail()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // POST /api/profile/{phone}/confirm-phone-change — verify OTP and update phone
    @PostMapping("/{phone}/confirm-phone-change")
    public ResponseEntity<?> confirmPhoneChange(@PathVariable String phone, @RequestBody Map<String, String> body) {
        String newPhone = body.get("newPhone");
        String otp      = body.get("otp");
        if (newPhone == null || otp == null)
            return ResponseEntity.badRequest().body(Map.of("message", "Phone and OTP required."));
        Optional<User> userOpt = userRepository.findByPhone(phone);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();
        User user = userOpt.get();
        boolean valid = otpService.verifyOtp(user.getEmail(), otp);
        if (!valid) return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP."));
        user.setPhone(newPhone);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Phone number updated successfully."));
    }

    // POST /api/profile/{phone}/request-email-change — sends OTP to new email    @PostMapping("/{phone}/request-email-change")
    public ResponseEntity<?> requestEmailChange(@PathVariable String phone, @RequestBody Map<String, String> body) {
        String newEmail = body.get("newEmail");
        if (newEmail == null || !newEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email."));
        Optional<User> user = userRepository.findByPhone(phone);
        if (user.isEmpty()) return ResponseEntity.notFound().build();
        try {
            otpService.sendOtp(user.get().getName(), phone, newEmail);
            return ResponseEntity.ok(Map.of("message", "OTP sent to " + newEmail));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", e.getMessage()));
        }
    }

    // POST /api/profile/{phone}/confirm-email-change — verify OTP and update email
    @PostMapping("/{phone}/confirm-email-change")
    public ResponseEntity<?> confirmEmailChange(@PathVariable String phone, @RequestBody Map<String, String> body) {
        String newEmail = body.get("newEmail");
        String otp      = body.get("otp");
        if (newEmail == null || otp == null)
            return ResponseEntity.badRequest().body(Map.of("message", "Email and OTP required."));
        boolean valid = otpService.verifyOtp(newEmail, otp);
        if (!valid) return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP."));
        return userRepository.findByPhone(phone).map(u -> {
            u.setEmail(newEmail);
            userRepository.save(u);
            return ResponseEntity.ok(Map.of("message", "Email updated successfully."));
        }).orElse(ResponseEntity.notFound().build());
    }
}
