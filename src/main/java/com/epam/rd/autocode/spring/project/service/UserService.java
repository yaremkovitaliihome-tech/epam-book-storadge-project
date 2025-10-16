package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.request.UserRegistrationDTO;
import com.epam.rd.autocode.spring.project.dto.request.UserRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;
import com.epam.rd.autocode.spring.project.model.User;

import java.util.List;
import java.util.UUID;

public interface UserService {

    List<UserResponseDTO> getAllUsers();

    UserResponseDTO getUserById(UUID id);

    UserResponseDTO createUser(UserRequestDTO user);

    UserResponseDTO updateUserById(UUID id,UserRequestDTO user);

    void disableUserById(UUID id);

    void enableUserById(UUID id);

    UserResponseDTO registerClient(UserRegistrationDTO userDto);

    UserResponseDTO createEmployee(UserRegistrationDTO userDto);

    User createUserEntity(UserRequestDTO dto);
}
