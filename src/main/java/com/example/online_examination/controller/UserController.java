
package com.example.online_examination.controller;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.example.online_examination.entity.User;
import com.example.online_examination.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;
    private final String adminRegistrationCode;

    public UserController(
            UserService userService,
            @Value("${app.admin-registration-code:}") String adminRegistrationCode
    ) {
        this.userService = userService;
        this.adminRegistrationCode = adminRegistrationCode;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(
            @RequestBody RegistrationRequest registration
    ) {
        User user = new User(
                registration.name(),
                registration.email(),
                registration.password(),
                "STUDENT"
        );
        User savedUser = userService.registerStudent(user);

        return ResponseEntity.ok(
                "Registration successful. User ID: " + savedUser.getId()
        );
    }

    @PostMapping("/register/admin")
    public ResponseEntity<?> registerAdmin(
            @RequestBody AdminRegistrationRequest registration
    ) {
        verifyAdminRegistrationCode(registration.inviteCode());

        User user = new User(
                registration.name(),
                registration.email(),
                registration.password(),
                "ADMIN"
        );
        User savedUser = userService.registerAdmin(user);

        return ResponseEntity.ok(
                "Admin registration successful. User ID: " + savedUser.getId()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User user) {
        User loggedInUser = userService.loginUser(
                user.getEmail(),
                user.getPassword()
        );

        return ResponseEntity.ok(
                new LoginResponse(
                        loggedInUser.getId(),
                        loggedInUser.getName(),
                        loggedInUser.getEmail(),
                        loggedInUser.getRole()
                )
        );
    }

    private void verifyAdminRegistrationCode(String inviteCode) {
        if (adminRegistrationCode.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Admin registration is not configured on this server"
            );
        }

        if (inviteCode == null || !MessageDigest.isEqual(
                adminRegistrationCode.getBytes(StandardCharsets.UTF_8),
                inviteCode.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Invalid admin invite code"
            );
        }
    }

    public record RegistrationRequest(String name, String email, String password) {
    }

    public record AdminRegistrationRequest(
            String name,
            String email,
            String password,
            String inviteCode
    ) {
    }

    public record LoginResponse(Long id, String name, String email, String role) {
    }
}
