package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.request.CartRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO;
import com.epam.rd.autocode.spring.project.security.JwtTokenProvider;
import com.epam.rd.autocode.spring.project.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CartResponseDTO> getUserCart(@RequestHeader("Authorization") String header) {
        UUID userId = extractUserId(header);
        return cartService.getAllCartItemsByUserId(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponseDTO addItem(
            @RequestHeader("Authorization") String header,
            @Valid @RequestBody CartRequestDTO body) {
        UUID userId = extractUserId(header);
        return cartService.createItem(userId, body);
    }

    @PatchMapping("/{cartItemId}/quantity")
    @ResponseStatus(HttpStatus.OK)
    public CartResponseDTO updateQuantity(
            @PathVariable UUID cartItemId,
            @Valid @RequestBody QuantityUpdateDTO quantity) {
        return cartService.updateQuantityById(cartItemId, quantity);
    }

    @DeleteMapping("/{cartItemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable UUID cartItemId) {
        cartService.deleteItemById(cartItemId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(@RequestHeader("Authorization") String header) {
        UUID userId = extractUserId(header);
        cartService.deleteAllItemsByUserId(userId);
    }

    private UUID extractUserId(String header) {
        String token = header.substring(7);
        return jwtTokenProvider.getUserIdFromToken(token);
    }
}
