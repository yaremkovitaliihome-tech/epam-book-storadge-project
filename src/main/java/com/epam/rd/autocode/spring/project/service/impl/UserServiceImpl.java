package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.UserRegistrationDTO;
import com.epam.rd.autocode.spring.project.dto.request.UserRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.exception.InvalidRequestException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll().stream().map(user -> modelMapper.map(user, UserResponseDTO.class)).toList();
    }

    @Override
    public UserResponseDTO getUserById(UUID id) {
        var user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        return modelMapper.map(user, UserResponseDTO.class);
    }

    @Override
    public UserResponseDTO createUser(UserRequestDTO userDto) {
        if(userRepository.existsByEmail(userDto.getEmail())){
            throw new EntityAlreadyExistsException("User with email '%s' already exists".formatted(userDto.getEmail()));
        }
        User user = modelMapper.map(userDto, User.class);
        if (user.getRole() == null) {
            user.setRole(UserRole.CLIENT);
        }
        return modelMapper.map(userRepository.save(user), UserResponseDTO.class);
    }

    @Override
    public UserResponseDTO registerClient(UserRegistrationDTO userDto) {
        if(userRepository.existsByEmail(userDto.getEmail())){
            throw new EntityAlreadyExistsException("User with email '%s' already exists".formatted(userDto.getEmail()));
        }
        User user = modelMapper.map(userDto, User.class);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setRole(UserRole.CLIENT);
        user.setEnabled(true);
        user.setBalance(new BigDecimal(1000));
        return modelMapper.map(userRepository.save(user), UserResponseDTO.class);
    }

    @Override
    public UserResponseDTO createEmployee(UserRegistrationDTO userDto) {
        if(userRepository.existsByEmail(userDto.getEmail())){
            throw new EntityAlreadyExistsException("User with email '%s' already exists".formatted(userDto.getEmail()));
        }
        User user = modelMapper.map(userDto, User.class);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setRole(UserRole.EMPLOYEE);
        user.setEnabled(true);
        user.setBalance(BigDecimal.ZERO);
        return modelMapper.map(userRepository.save(user), UserResponseDTO.class);
    }

    @Override
    public UserResponseDTO updateUserById(UUID id, UserRequestDTO user) {
        User existing = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));

        modelMapper.map(user, existing);
        existing = userRepository.save(existing);
        return modelMapper.map(existing, UserResponseDTO.class);
    }

    @Override
    public void disableUserById(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        if(user.getRole() == UserRole.ADMIN){
            throw new InvalidRequestException("You can't block Admin ");
        }
        if (!user.getEnabled()) return;
        user.setEnabled(false);
        userRepository.save(user);
    }

    @Override
    public void enableUserById(UUID id){
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found with id: " + id));
        if(user.getRole() == UserRole.ADMIN){
            throw new InvalidRequestException("You can't block Admin ");
        }
        if (user.getEnabled()) return;
        user.setEnabled(true);
        userRepository.save(user);
    }

    public User createUserEntity(UserRequestDTO dto) {
        User user = new User();
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setPhone(dto.getPhone());
        user.setEnabled(false);
        user.setRole(UserRole.CLIENT);
        return userRepository.save(user);
    }
}
