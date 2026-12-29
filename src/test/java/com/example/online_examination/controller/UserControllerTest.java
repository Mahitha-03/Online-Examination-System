package com.example.online_examination.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import com.example.online_examination.entity.User;
import com.example.online_examination.service.UserService;

class UserControllerTest {

    @Test
    void loginReturnsUserDetailsWithoutPassword() {
        UserService userService = mock(UserService.class);
        User user = new User("Student", "student@example.com", "secret", "STUDENT");
        user.setId(7L);
        when(userService.loginUser("student@example.com", "secret")).thenReturn(user);
        UserController controller = new UserController(userService);

        ResponseEntity<?> response = controller.loginUser(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UserController.LoginResponse body = assertInstanceOf(
                UserController.LoginResponse.class,
                response.getBody()
        );
        assertEquals(7L, body.id());
        assertEquals("Student", body.name());
        assertEquals("student@example.com", body.email());
        assertEquals("STUDENT", body.role());
    }

    @Test
    void statusErrorsReturnMessageWithoutStackTrace() {
        ApiExceptionHandler handler = new ApiExceptionHandler();
        ResponseEntity<Map<String, String>> response = handler.handleStatusException(
                new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password")
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(
                Map.of("message", "Invalid email or password"),
                response.getBody()
        );
    }
}
