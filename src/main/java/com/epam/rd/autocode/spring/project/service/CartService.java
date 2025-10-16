package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.request.CartRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CartService {

    List<CartResponseDTO> getAllCartItemsByUserId(UUID id);

    CartResponseDTO createItem(UUID id,CartRequestDTO cart);

    CartResponseDTO updateQuantityById(UUID id, QuantityUpdateDTO quantity);

    void deleteItemById(UUID id);

    void deleteAllItemsByUserId(UUID id);
}
