package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.auth.JwtResponse;
import com.epam.rd.autocode.spring.project.dto.auth.LoginRequest;
import com.epam.rd.autocode.spring.project.dto.request.UserRegistrationDTO;
import com.epam.rd.autocode.spring.project.dto.response.UserResponseDTO;
import com.epam.rd.autocode.spring.project.security.CustomUserDetails;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.epam.rd.autocode.spring.project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;

    @PostMapping("/login")
    public JwtResponse login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
            JwtResponse jwtResponse = new JwtResponse();
            jwtResponse.setToken(jwtTokenProvider.generateToken(user));
            return jwtResponse;
        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid email or password");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createEmployee")
    public UserResponseDTO createEmployee(@RequestBody UserRegistrationDTO user) {
        return userService.createEmployee(user);
    }

    @PreAuthorize("!isAuthenticated()") // тільки неавторизовані користувачі
    @PostMapping("/register")
    public UserResponseDTO register(@RequestBody UserRegistrationDTO user) {
        return userService.registerClient(user);
    }
}
