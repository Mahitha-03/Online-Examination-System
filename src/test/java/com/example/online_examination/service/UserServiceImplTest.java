package com.example.online_examination.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.online_examination.entity.User;
import com.example.online_examination.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void registerStudentReturnsConflictWhenEmailIsAlreadyRegistered() {
        User user = new User("Student", "student@example.com", "password", "STUDENT");
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerStudent(user)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Email is already registered", exception.getReason());
    }

    @Test
    void registerStudentCannotAssignAdminRoleFromRequest() {
        User user = new User("Student", "student@example.com", "password", "ADMIN");
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        User savedUser = userService.registerStudent(user);

        assertEquals("STUDENT", savedUser.getRole());
    }

    @Test
    void registerAdminAssignsAdminRole() {
        User user = new User("Admin", "admin@example.com", "password", "STUDENT");
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        User savedUser = userService.registerAdmin(user);

        assertEquals("ADMIN", savedUser.getRole());
    }
}
