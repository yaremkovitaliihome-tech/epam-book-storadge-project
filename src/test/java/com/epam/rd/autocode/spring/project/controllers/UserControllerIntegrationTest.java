package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.request.UserRequestDTO;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.security.CustomUserDetails;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String clientToken;
    private UUID existingUserId;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User admin = new User();
        admin.setId(UUID.randomUUID());
        admin.setEmail("admin@test.com");
        admin.setPassword(passwordEncoder.encode("password"));
        admin.setName("Admin");
        admin.setRole(UserRole.ADMIN);
        admin.setEnabled(true);
        admin = userRepository.save(admin);

        User client = new User();
        client.setId(UUID.randomUUID());
        client.setEmail("client@test.com");
        client.setPassword(passwordEncoder.encode("password"));
        client.setName("Client");
        client.setRole(UserRole.CLIENT);
        client.setEnabled(true);
        client = userRepository.save(client);

        existingUserId = client.getId();

        adminToken = "Bearer " + jwtTokenProvider.generateToken(new CustomUserDetails(admin));
        clientToken = "Bearer " + jwtTokenProvider.generateToken(new CustomUserDetails(client));
    }

    @Test
    void getAllUsers_asAdmin_returnsOk() throws Exception {
        mockMvc.perform(get("/users")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    void getUserById_asClient_returnsOk() throws Exception {
        mockMvc.perform(get("/users/{id}", existingUserId)
                        .header("Authorization", clientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client@test.com"));
    }

    @Test
    void updateUserById_asClient_returnsUpdatedUser() throws Exception {
        UserRequestDTO request = new UserRequestDTO();
        request.setEmail("newmail@test.com");
        request.setPassword("newpass");
        request.setName("Updated Client");
        request.setPhone("111111");

        String body = """
            {
              "email": "newmail@test.com",
              "password": "newpass",
              "name": "Updated Client",
              "phone": "111111"
            }
            """;

        mockMvc.perform(put("/users/{id}", existingUserId)
                        .header("Authorization", clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("newmail@test.com"))
                .andExpect(jsonPath("$.name").value("Updated Client"));
    }

    @Test
    void deactivateUserById_asAdmin_returnsNoContent() throws Exception {
        mockMvc.perform(patch("/users/{id}/disable", existingUserId)
                        .header("Authorization", adminToken))
                .andExpect(status().isNoContent());
    }
}
