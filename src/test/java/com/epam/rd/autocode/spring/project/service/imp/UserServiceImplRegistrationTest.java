package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.UserRegistrationDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplRegistrationTest {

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
    void registerClient_Success() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setEmail("client@x.com");
        dto.setPassword("123456");
        UserResponseDTO response = new UserResponseDTO();

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(modelMapper.map(eq(dto), eq(User.class))).thenAnswer(inv -> {
            User u = new User();
            u.setEmail(dto.getEmail());
            u.setPassword(dto.getPassword());
            return u;
        });
        when(passwordEncoder.encode("123456")).thenReturn("encoded");
        when(modelMapper.map(any(User.class), eq(UserResponseDTO.class))).thenReturn(response);

        userService.registerClient(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals(UserRole.CLIENT, saved.getRole());
        assertTrue(saved.getEnabled());
        assertEquals(new BigDecimal(1000), saved.getBalance());
        assertEquals("client@x.com", saved.getEmail());
        assertEquals("encoded", saved.getPassword());
    }



    @Test
    void registerClient_AlreadyExists_ThrowsException() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setEmail("exists@mail.com");
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);
        assertThrows(EntityAlreadyExistsException.class, () -> userService.registerClient(dto));
    }

    @Test
    void createEmployee_Success() {
        UserRegistrationDTO dto = new UserRegistrationDTO();
        dto.setEmail("emp@x.com");
        dto.setPassword("pass");
        UserResponseDTO response = new UserResponseDTO();

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(modelMapper.map(eq(dto), eq(User.class))).thenAnswer(inv -> {
            User u = new User();
            u.setEmail(dto.getEmail());
            u.setPassword(dto.getPassword());
            return u;
        });
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(modelMapper.map(any(User.class), eq(UserResponseDTO.class))).thenReturn(response);

        userService.createEmployee(dto);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals(UserRole.EMPLOYEE, saved.getRole());
        assertTrue(saved.getEnabled());
        assertEquals(BigDecimal.ZERO, saved.getBalance());
        assertEquals("emp@x.com", saved.getEmail());
        assertEquals("encoded", saved.getPassword());
    }

}
