package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.exception.InvalidRequestException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplEnableDisableTest {

    private UserRepository userRepository;
    private ModelMapper modelMapper;
    private PasswordEncoder passwordEncoder;
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        modelMapper = mock(ModelMapper.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserServiceImpl(userRepository, modelMapper, passwordEncoder);
    }

    @Test
    void disableUserById_DisablesNonAdmin() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setRole(UserRole.CLIENT);
        user.setEnabled(true);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        userService.disableUserById(id);

        assertFalse(user.getEnabled());
        verify(userRepository).save(user);
    }

    @Test
    void disableUserById_Admin_ThrowsInvalidRequest() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setRole(UserRole.ADMIN);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        assertThrows(InvalidRequestException.class, () -> userService.disableUserById(id));
    }

    @Test
    void enableUserById_EnablesNonAdmin() {
        UUID id = UUID.randomUUID();
        User user = new User();
        user.setRole(UserRole.CLIENT);
        user.setEnabled(false);

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        userService.enableUserById(id);

        assertTrue(user.getEnabled());
        verify(userRepository).save(user);
    }

    @Test
    void enableUserById_NotFound_ThrowsEntityNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.enableUserById(id));
    }
}
