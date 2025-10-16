package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.request.BookItemRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookItemResponseDTO;

import java.util.List;
import java.util.UUID;

public interface BookItemService {

    List<BookItemResponseDTO> getItemsByAcceptedEmployee(UUID orderId, UUID employeeId);

    BookItemResponseDTO createItem(BookItemRequestDTO dto, UUID employeeId);

    BookItemResponseDTO updateQuantityById(UUID itemId, QuantityUpdateDTO dto, UUID employeeId);

    void deleteItemById(UUID itemId, UUID employeeId);

    void deleteAllItemsByOrderId(UUID id);
}
