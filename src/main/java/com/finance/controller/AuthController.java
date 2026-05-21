package com.finance.controller;

import com.finance.model.entity.UserEntity;
import com.finance.repository.UserRepository;
import com.finance.service.GoogleAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Period;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final GoogleAuthService googleAuthService;

    @Autowired
    public AuthController(UserRepository userRepository, GoogleAuthService googleAuthService) {
        this.userRepository = userRepository;
        this.googleAuthService = googleAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String password = payload.get("password");

        try {
            Optional<UserEntity> userOpt = userRepository.findByEmail(email);
            if (userOpt.isPresent() && userOpt.get().getPasswordHash().equals(password)) {
                UserEntity user = userOpt.get();
                return ResponseEntity.ok().body(Map.of(
                        "success", true,
                        "userId", user.getId(),
                        "name", user.getFirstName() + " " + user.getLastName(),
                        "email", user.getEmail()
                ));
            } else {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "Invalid email or password."));
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Database Error: " + e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String email = payload.get("email");
        String password = payload.get("password");
        String mobile = payload.get("mobile");
        String dobInput = payload.get("dob");

        try {
            if (userRepository.findByEmail(email).isPresent()) {
                return ResponseEntity.status(400).body(Map.of("success", false, "message", "Email already in use."));
            }

            LocalDate dob = LocalDate.parse(dobInput);
            if (Period.between(dob, LocalDate.now()).getYears() < 18) {
                return ResponseEntity.status(400).body(Map.of("success", false, "message", "You must be at least 18 years old to register."));
            }

            String[] nameParts = name.split(" ", 2);
            UserEntity newUser = UserEntity.builder()
                    .email(email)
                    .passwordHash(password)
                    .firstName(nameParts[0])
                    .lastName(nameParts.length > 1 ? nameParts[1] : "")
                    .mobile(mobile)
                    .dateOfBirth(dob)
                    .isActive(true)
                    .isVerified(false)
                    .build();

            userRepository.save(newUser);
            return ResponseEntity.ok().body(Map.of("success", true, "message", "Registration Successful! Please login."));
        } catch (java.time.format.DateTimeParseException dtpe) {
            return ResponseEntity.status(400).body(Map.of("success", false, "message", "Invalid Date format. Use YYYY-MM-DD."));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Database Error: " + e.getMessage()));
        }
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> payload) {
        String token = payload.get("token");
        if (token == null || token.isEmpty()) {
            return ResponseEntity.status(400).body(Map.of("success", false, "message", "No token provided"));
        }
        
        try {
            // Very simple JWT payload extractor for Google Identity Services
            String[] parts = token.split("\\.");
            if (parts.length < 2) return ResponseEntity.status(400).body(Map.of("success", false, "message", "Invalid Token format"));
            
            String payloadJson = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
            com.google.gson.JsonObject jsonObject = com.google.gson.JsonParser.parseString(payloadJson).getAsJsonObject();
            
            String email = jsonObject.get("email").getAsString();
            String name = jsonObject.has("name") ? jsonObject.get("name").getAsString() : email;
            
            Optional<UserEntity> userOpt = userRepository.findByEmail(email);
            UserEntity user;
            if (userOpt.isEmpty()) {
                user = UserEntity.builder()
                        .email(email)
                        .firstName(name)
                        .lastName("")
                        .passwordHash("google_oauth")
                        .dateOfBirth(LocalDate.now().minusYears(18))
                        .isActive(true)
                        .isVerified(true)
                        .build();
                user = userRepository.save(user);
            } else {
                user = userOpt.get();
            }
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "userId", user.getId(),
                    "name", user.getFirstName() + " " + user.getLastName(),
                    "email", user.getEmail()
            ));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Error verifying Google Token: " + e.getMessage()));
        }
    }

    @GetMapping("/google/desktop")
    public ResponseEntity<?> googleLoginDesktop() {
        try {
            com.google.api.services.oauth2.model.Userinfo userInfo = googleAuthService.authenticate();
            String email = userInfo.getEmail();
            String name = userInfo.getName() != null ? userInfo.getName() : email;
            
            Optional<UserEntity> userOpt = userRepository.findByEmail(email);
            UserEntity user;
            if (userOpt.isEmpty()) {
                user = UserEntity.builder()
                        .email(email)
                        .firstName(name)
                        .lastName("")
                        .passwordHash("google_oauth")
                        .dateOfBirth(LocalDate.now().minusYears(18))
                        .isActive(true)
                        .isVerified(true)
                        .build();
                user = userRepository.save(user);
            } else {
                user = userOpt.get();
            }
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "userId", user.getId(),
                    "name", user.getFirstName() + " " + user.getLastName(),
                    "email", user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("success", false, "message", "Google Auth Error (Desktop flow): " + e.getMessage()));
        }
    }
}
