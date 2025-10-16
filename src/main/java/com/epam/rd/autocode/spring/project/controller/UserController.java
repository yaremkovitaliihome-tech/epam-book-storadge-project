package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.request.UserRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;

import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.epam.rd.autocode.spring.project.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDTO> getAllUsers(@RequestHeader("Authorization") String header) {
        UUID adminId = extractUserId(header);
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDTO getUserById(@RequestHeader("Authorization") String header,
                                       @PathVariable UUID id) {
        UUID requesterId = extractUserId(header);
        return userService.getUserById(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserResponseDTO updateUserById(@RequestHeader("Authorization") String header,
                                          @PathVariable UUID id,
                                          @Valid @RequestBody UserRequestDTO user) {
        UUID requesterId = extractUserId(header);
        return userService.updateUserById(id, user);
    }

    @PatchMapping("/{id}/disable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void deactivateUserById(@RequestHeader("Authorization") String header,
                                   @PathVariable UUID id) {
        UUID adminId = extractUserId(header);
        userService.disableUserById(id);
    }

    @PatchMapping("/{id}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void activateUserById(@RequestHeader("Authorization") String header,
                                 @PathVariable UUID id) {
        UUID adminId = extractUserId(header);
        userService.enableUserById(id);
    }

    private UUID extractUserId(String header) {
        String token = header.substring(7);
        return jwtTokenProvider.getUserIdFromToken(token);
    }
}
