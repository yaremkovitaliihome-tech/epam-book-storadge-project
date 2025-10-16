package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.request.BookItemRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookItemResponseDTO;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.epam.rd.autocode.spring.project.service.BookItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class BookItemController {

    private final BookItemService bookItemService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping("/items/{orderId}")
    @ResponseStatus(HttpStatus.OK)
    public List<BookItemResponseDTO> getAllItemsByOrder(@PathVariable UUID orderId,
                                                        @RequestHeader("Authorization") String header) {
        UUID employeeId = extractUserId(header);
        return bookItemService.getItemsByAcceptedEmployee(orderId, employeeId);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public BookItemResponseDTO createItem(@RequestHeader("Authorization") String header,
                                          @Valid @RequestBody BookItemRequestDTO bookItem) {
        UUID employeeId = extractUserId(header);
        return bookItemService.createItem(bookItem, employeeId);
    }

    @PatchMapping("/items/{id}")
    @ResponseStatus(HttpStatus.OK)
    public BookItemResponseDTO updateQuantityById(@RequestHeader("Authorization") String header,
                                                  @PathVariable UUID id,
                                                  @Valid @RequestBody QuantityUpdateDTO quantity) {
        UUID employeeId = extractUserId(header);
        return bookItemService.updateQuantityById(id, quantity, employeeId);
    }

    @DeleteMapping("/items/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItemById(@RequestHeader("Authorization") String header,
                               @PathVariable UUID id) {
        UUID employeeId = extractUserId(header);
        bookItemService.deleteItemById(id, employeeId);
    }

    private UUID extractUserId(String header) {
        String token = header.substring(7);
        return jwtTokenProvider.getUserIdFromToken(token);
    }
}
