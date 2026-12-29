package com.example.online_examination.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.mockito.ArgumentCaptor;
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
        UserController controller = new UserController(userService, "invite");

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
    void studentRegistrationAlwaysCreatesStudentRole() {
        UserService userService = mock(UserService.class);
        when(userService.registerStudent(any(User.class))).thenAnswer(
                invocation -> invocation.getArgument(0)
        );
        UserController controller = new UserController(userService, "invite");

        controller.registerStudent(
                new UserController.RegistrationRequest(
                        "Student",
                        "student@example.com",
                        "password"
                )
        );

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).registerStudent(userCaptor.capture());
        assertEquals("STUDENT", userCaptor.getValue().getRole());
    }

    @Test
    void adminRegistrationRequiresTheConfiguredInviteCode() {
        UserService userService = mock(UserService.class);
        UserController controller = new UserController(userService, "expected");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.registerAdmin(
                        new UserController.AdminRegistrationRequest(
                                "Admin",
                                "admin@example.com",
                                "password",
                                "wrong"
                        )
                )
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    @Test
    void adminRegistrationCreatesAdminWhenInviteCodeMatches() {
        UserService userService = mock(UserService.class);
        when(userService.registerAdmin(any(User.class))).thenAnswer(
                invocation -> invocation.getArgument(0)
        );
        UserController controller = new UserController(userService, "expected");

        controller.registerAdmin(
                new UserController.AdminRegistrationRequest(
                        "Admin",
                        "admin@example.com",
                        "password",
                        "expected"
                )
        );

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).registerAdmin(userCaptor.capture());
        assertEquals("ADMIN", userCaptor.getValue().getRole());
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
