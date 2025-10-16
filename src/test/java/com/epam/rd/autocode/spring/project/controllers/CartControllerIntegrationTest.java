package com.epam.rd.autocode.spring.project.controllers;


import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.CartRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.security.CustomUserDetails;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String userToken;
    private UUID bookId;

    @BeforeEach
    void setUp() {
        cartRepository.deleteAll();
        userRepository.deleteAll();
        bookRepository.deleteAll();

        // створюємо користувача
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("user@test.com");
        user.setPassword(passwordEncoder.encode("password"));
        user.setName("User");
        user.setRole(UserRole.CLIENT);
        user.setEnabled(true);
        userRepository.save(user);

        userToken = "Bearer " + jwtTokenProvider.generateToken(new CustomUserDetails(user));

        // створюємо книгу
        Book book = new Book();
        book.setId(UUID.randomUUID());
        book.setName("Test Book");
        book.setGenre("Fantasy");
        book.setAuthor("Author");
        book.setPrice(new BigDecimal("99.99"));
        book.setPublicationDate(LocalDate.now());
        book.setPages(300);
        bookRepository.save(book);
        bookId = book.getId();
    }

    @Test
    void addItem_createsNewCartItem() throws Exception {
        String body = """
            {
              "bookId": "%s",
              "quantity": 2
            }
            """.formatted(bookId);

        mockMvc.perform(post("/cart")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.book.name").value("Test Book"))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void getUserCart_returnsOk() throws Exception {
        // спочатку додаємо книжку
        String body = """
            {
              "bookId": "%s",
              "quantity": 1
            }
            """.formatted(bookId);

        mockMvc.perform(post("/cart")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        // потім отримуємо
        mockMvc.perform(get("/cart")
                        .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].book.name").value("Test Book"));
    }

    @Test
    void updateQuantity_updatesCartItem() throws Exception {
        // додаємо товар
        String body = """
            {
              "bookId": "%s",
              "quantity": 1
            }
            """.formatted(bookId);

        var response = mockMvc.perform(post("/cart")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();

        String json = response.getResponse().getContentAsString();
        String cartItemId = json.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        // оновлюємо кількість
        String updateBody = """
            {
              "quantity": 5
            }
            """;

        mockMvc.perform(patch("/cart/{id}/quantity", cartItemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));
    }



    @Test
    void deleteItem_removesCartItem() throws Exception {
        String body = """
        {
          "bookId": "%s",
          "quantity": 1
        }
        """.formatted(bookId);

        var response = mockMvc.perform(post("/cart")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn();

        String json = response.getResponse().getContentAsString();
        String cartItemId = JsonPath.read(json, "$.id");
        System.out.println("Cart item id = " + cartItemId);

        mockMvc.perform(delete("/cart/{id}", cartItemId))
                .andExpect(status().isNoContent());
    }

}
