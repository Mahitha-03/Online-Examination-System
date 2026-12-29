
package com.example.online_examination.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.online_examination.entity.User;
import com.example.online_examination.service.UserService;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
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

    public record RegistrationRequest(String name, String email, String password) {
    }

    public record AdminRegistrationRequest(
            String name,
            String email,
            String password
    ) {
    }

    public record LoginResponse(Long id, String name, String email, String role) {
    }
}
