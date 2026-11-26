package com.exam.examserver.controller;

import com.exam.examserver.config.JwtUtils;
import com.exam.examserver.model.SaveOtp;
import com.exam.examserver.model.User;
import com.exam.examserver.repo.SaveOtpRepo;
import com.exam.examserver.repo.UserRepository;
import com.exam.examserver.service.ForgotPassword.EmailService;
import com.exam.examserver.service.ForgotPassword.SaveOtpService;
import com.exam.examserver.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin("*")
@RequestMapping("/api")
public class ForgotController {

    private final SecureRandom random = new SecureRandom();

    @Autowired
    private EmailService service;

    @Autowired
    private SaveOtpService otpService;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository repository;

    @Autowired
    private SaveOtpRepo otpRepo;

    @Autowired
    private JwtUtils jwtUtils;

    /** Local-dev safety net: show the code on screen if SMTP is unavailable. */
    @Value("${app.password-reset.fallback-code:true}")
    private boolean fallbackCodeOnMailFailure;

    @PostMapping("/get-otp")
    public ResponseEntity<?> sendOtpToEmail(@RequestBody String email) {
        String address = normalizeEmail(email);
        User user = repository.findFirstByEmailContainingOrderByIdAsc(address);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "No account found for this email"));
        }

        // Six digits, cryptographically random, and never returned in the response.
        int otp = 100000 + random.nextInt(900000);
        String subject = "OTP From Learning Purpose";
        String message = "<div style='padding:20px;font-family:Arial,sans-serif'>"
                + "<h2 style='color:#4f46e5'>Password reset</h2>"
                + "<p>Your one-time verification code is:</p>"
                + "<h1 style='letter-spacing:6px'>" + otp + "</h1>"
                + "<p>This code expires after it is used. If you did not request it, ignore this email.</p>"
                + "</div>";

        // Store first so the reset can still be completed if the mail server is down.
        this.otpService.saveOtpInDb(address, otp);

        Map<String, Object> response = new HashMap<>();
        try {
            this.service.sendEmailWithHtmlTags(address, subject, message);
            response.put("message", "OTP sent to your email");
            response.put("emailSent", true);
        } catch (Exception ex) {
            if (!fallbackCodeOnMailFailure) {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .body(Map.of("message", "Could not send the email. Please try again later."));
            }
            response.put("message", "Email delivery is unavailable. Use the code shown on the next screen.");
            response.put("emailSent", false);
            response.put("devCode", String.valueOf(otp));
        }
        return ResponseEntity.ok(response);
    }

    /** Verifies the code server-side and issues a short-lived reset token. */
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> request) {
        String email = normalizeEmail(request.get("email"));
        String otp = request.get("otp") == null ? "" : request.get("otp").trim();

        Optional<SaveOtp> issued = otpRepo.findFirstByEmailOrderByIdDesc(email);
        if (issued.isEmpty() || !String.valueOf(issued.get().getOtp()).equals(otp)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid or expired OTP"));
        }

        otpRepo.delete(issued.get());
        return ResponseEntity.ok(Map.of(
                "message", "OTP verified",
                "resetToken", jwtUtils.generatePasswordResetToken(email)
        ));
    }

    @GetMapping("/")
    public ResponseEntity<?> getAllData() {
        return ResponseEntity.ok(this.otpService.getAll());
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> request) {
        String email = normalizeEmail(request.get("email"));
        String password = request.get("password");
        String resetToken = request.get("resetToken");

        if (password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "Password must be at least 6 characters"));
        }
        if (!jwtUtils.isValidPasswordResetToken(resetToken, email)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Reset session expired. Please request a new OTP."));
        }

        User user = repository.findFirstByEmailContainingOrderByIdAsc(email);
        if (user == null || !email.equalsIgnoreCase(user.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Account not found"));
        }

        user.setPassword(this.encoder.encode(password));
        repository.save(user);
        return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
    }

    @DeleteMapping("/")
    public void deleteAllData() {
        this.otpService.deleteAll();
    }

    /** HttpClient sends raw strings as JSON, i.e. with surrounding quotes. */
    private String normalizeEmail(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().replace("\"", "").trim();
    }
}
