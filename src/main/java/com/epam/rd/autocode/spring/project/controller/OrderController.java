package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.request.OrderAdminRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.OrderStatusUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderBoardDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderResponseDTO;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/status/created")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderBoardDTO> getAllCreatedOrders() {
        return orderService.getAllOrdersForBoard();
    }

    @GetMapping("/status/not-created")
    @ResponseStatus(HttpStatus.OK)
        public List<OrderBoardDTO> getAllNotCreatedOrders() {
        return orderService.getAllNotCreatedOrdersForBoard();
    }

    @GetMapping("/user")
    @ResponseStatus(HttpStatus.OK)
    public List<OrderResponseDTO> getAllOrdersByClient(@RequestHeader("Authorization") String header) {
        UUID userId = extractUserId(header);
        return orderService.getAllOrdersByClientId(userId);
    }

    @PostMapping("/user/cart")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrderFromCart(@RequestHeader("Authorization") String header) {
        UUID userId = extractUserId(header);
        return orderService.createOrderFromCart(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrder(@Valid @RequestBody OrderAdminRequestDTO orderDto) {
        return orderService.createOrder(orderDto);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<OrderResponseDTO> updateOrderById(@PathVariable UUID id,
                                                            @Valid @RequestBody OrderAdminRequestDTO orderDto) {
        try {
            return ResponseEntity.ok(orderService.updateOrderById(id, orderDto));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/status/{id}")
    public OrderResponseDTO updateOrderStatus(@PathVariable UUID id,
                                              @Valid @RequestBody OrderStatusUpdateDTO statusDto,
                                              @RequestHeader("Authorization") String header) {
        UUID employeeId = extractUserId(header);
        return orderService.updateOrderStatus(id, statusDto, employeeId);
    }

    @PatchMapping("/assign/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDTO assignEmployeeToOrder(@PathVariable UUID id,
                                                  @RequestHeader("Authorization") String header) {
        UUID employeeId = extractUserId(header);
        return orderService.assignEmployeeToOrder(id, employeeId);
    }


    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponseDTO getOrderById(@PathVariable UUID id) {
        return orderService.getOrderById(id);
    }

    private UUID extractUserId(String header) {
        String token = header.substring(7);
        return jwtTokenProvider.getUserIdFromToken(token);
    }
}
