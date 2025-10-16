package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.UserRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {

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
    void getAllUsers_ReturnsList() {
        User user = new User();
        UserResponseDTO dto = new UserResponseDTO();
        when(userRepository.findAll()).thenReturn(List.of(user));
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(dto);

        List<UserResponseDTO> result = userService.getAllUsers();

        assertEquals(1, result.size());
        verify(userRepository).findAll();
    }

    @Test
    void getUserById_Found_ReturnsDto() {
        UUID id = UUID.randomUUID();
        User user = new User();
        UserResponseDTO dto = new UserResponseDTO();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(dto);

        UserResponseDTO result = userService.getUserById(id);

        assertNotNull(result);
        verify(userRepository).findById(id);
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.getUserById(id));
    }

    @Test
    void createUser_AlreadyExists_ThrowsException() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setEmail("test@mail.com");
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);

        assertThrows(EntityAlreadyExistsException.class, () -> userService.createUser(dto));
    }

    @Test
    void createUser_Success_SetsDefaultRoleAndReturnsDto() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setEmail("test@mail.com");
        User user = new User();
        user.setRole(null);
        UserResponseDTO response = new UserResponseDTO();

        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        when(modelMapper.map(dto, User.class)).thenReturn(user);
        when(userRepository.save(user)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(response);

        UserResponseDTO result = userService.createUser(dto);

        assertNotNull(result);
        assertEquals(UserRole.CLIENT, user.getRole());
    }

    @Test
    void updateUserById_Found_UpdatesUser() {
        UUID id = UUID.randomUUID();
        UserRequestDTO dto = new UserRequestDTO();
        User user = new User();
        UserResponseDTO response = new UserResponseDTO();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        when(modelMapper.map(user, UserResponseDTO.class)).thenReturn(response);

        UserResponseDTO result = userService.updateUserById(id, dto);

        assertNotNull(result);
        verify(modelMapper).map(dto, user);
    }

    @Test
    void updateUserById_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> userService.updateUserById(id, new UserRequestDTO()));
    }
}
