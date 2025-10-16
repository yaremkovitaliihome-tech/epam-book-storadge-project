package com.epam.rd.autocode.spring.project.controllers;

import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.*;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class BookItemControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private UserRepository userRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookItemRepository bookItemRepository;

    private String employeeToken;
    private UUID orderId;
    private UUID bookId;

    @BeforeEach
    void setup() {
        bookItemRepository.deleteAll();
        orderRepository.deleteAll();
        bookRepository.deleteAll();
        userRepository.deleteAll();

        // 1. Створюємо користувача EMPLOYEE
        User employee = new User();
        employee.setEmail("emp@test.com");
        employee.setPassword(passwordEncoder.encode("password"));
        employee.setName("Emp");
        employee.setEnabled(true);
        employee.setRole(UserRole.EMPLOYEE);
        employee = userRepository.saveAndFlush(employee);

        employeeToken = "Bearer " + jwtTokenProvider.generateToken(new CustomUserDetails(employee));

        // 2. Створюємо книгу
        Book book = new Book();
        book.setName("Book A");
        book.setAuthor("Author");
        book.setPrice(new BigDecimal("50.00"));
        book.setGenre("Drama");
        book.setPublicationDate(LocalDate.now());
        book = bookRepository.saveAndFlush(book);
        bookId = book.getId();

        // 3. Створюємо ордер і одразу зберігаємо з employee
        Order order = new Order();
        order.setClient(employee);
        order.setEmployee(employee);
        order.setOrderDate(LocalDateTime.now());
        order.setPrice(BigDecimal.ZERO);
        order = orderRepository.saveAndFlush(order);
        orderId = order.getId();
    }

    @Test
    void createItem_returnsCreated() throws Exception {
        String body = """
            {
              "order": "%s",
              "book": "%s",
              "quantity": 2
            }
            """.formatted(orderId, bookId);

        mockMvc.perform(post("/orders/items")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.book.name").value("Book A"))
                .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void updateQuantity_returnsUpdated() throws Exception {
        // додаємо item
        String createBody = """
            {
              "order": "%s",
              "book": "%s",
              "quantity": 1
            }
            """.formatted(orderId, bookId);

        var res = mockMvc.perform(post("/orders/items")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andReturn();

        String json = res.getResponse().getContentAsString();
        String itemId = com.jayway.jsonpath.JsonPath.read(json, "$.id");

        // оновлюємо кількість
        String updateBody = """
            {
              "quantity": 5
            }
            """;

        mockMvc.perform(patch("/orders/items/{id}", itemId)
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void deleteItem_removesSuccessfully() throws Exception {
        // створюємо item
        String createBody = """
            {
              "order": "%s",
              "book": "%s",
              "quantity": 1
            }
            """.formatted(orderId, bookId);

        var res = mockMvc.perform(post("/orders/items")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andReturn();

        String json = res.getResponse().getContentAsString();
        String itemId = com.jayway.jsonpath.JsonPath.read(json, "$.id");

        mockMvc.perform(delete("/orders/items/{id}", itemId)
                        .header("Authorization", employeeToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void getItemsByOrder_returnsOk() throws Exception {
        // додаємо item
        String body = """
            {
              "order": "%s",
              "book": "%s",
              "quantity": 1
            }
            """.formatted(orderId, bookId);

        mockMvc.perform(post("/orders/items")
                        .header("Authorization", employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        // отримуємо список
        mockMvc.perform(get("/orders/{orderId}/items", orderId)
                        .header("Authorization", employeeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].book.name").value("Book A"));
    }
}
