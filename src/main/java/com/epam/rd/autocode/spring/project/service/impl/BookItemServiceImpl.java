package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.request.BookItemRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookItemResponseDTO;
import com.epam.rd.autocode.spring.project.mapper.BookItemMapper;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookItemServiceImpl implements BookItemService {

    private final BookItemRepository bookItemRepository;
    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BookItemMapper bookItemMapper;

    @Override
    public List<BookItemResponseDTO> getItemsByAcceptedEmployee(UUID orderId, UUID employeeId) {
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        if (employee.getRole() == UserRole.ADMIN) {
            return bookItemRepository.findAll()
                    .stream()
                    .map(item -> bookItemMapper.toResponseDto(item))
                    .toList();
        }

        Order order = orderRepository.findById(orderId).orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        validateAccess(order, employeeId);

        return bookItemRepository.findAllByOrderId(orderId)
                .stream()
                .map(item -> bookItemMapper.toResponseDto(item))
                .toList();
    }


    @Override
    @Transactional
    public BookItemResponseDTO createItem(BookItemRequestDTO dto, UUID employeeId) {
        Order order = orderRepository.findById(dto.getOrder())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        validateAccess(order, employeeId);

        Book book = bookRepository.findById(dto.getBook())
                .orElseThrow(() -> new EntityNotFoundException("Book not found"));

        BookItem item = new BookItem();
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(dto.getQuantity());

        BookItem saved = bookItemRepository.save(item);
        recalculateOrderPrice(order);
        return bookItemMapper.toResponseDto(saved);
    }


    @Override
    @Transactional
    public BookItemResponseDTO updateQuantityById(UUID itemId, QuantityUpdateDTO dto, UUID employeeId) {
        BookItem item = bookItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("BookItem not found"));

        validateAccess(item.getOrder(), employeeId);

        item.setQuantity(dto.getQuantity());
        bookItemRepository.save(item);

        recalculateOrderPrice(item.getOrder());
        return bookItemMapper.toResponseDto(item);
    }


    @Override
    @Transactional
    public void deleteItemById(UUID itemId, UUID employeeId) {
        BookItem item = bookItemRepository.findById(itemId)
                .orElseThrow(() -> new EntityNotFoundException("BookItem not found"));

        validateAccess(item.getOrder(), employeeId);

        bookItemRepository.delete(item);
        recalculateOrderPrice(item.getOrder());
    }

    @Override
    public void deleteAllItemsByOrderId(UUID id){
        if(!orderRepository.existsById(id)){
            throw new EntityNotFoundException("Order not found with id: " + id);
        }
        bookItemRepository.deleteAllByOrderId(id);
    }

    /** Перерахунок total price */
    private void recalculateOrderPrice(Order order) {
        BigDecimal total = bookItemRepository.findAllByOrderId(order.getId()).stream()
                .map(bi -> bi.getBook().getPrice()
                        .multiply(BigDecimal.valueOf(bi.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setPrice(total);
        orderRepository.save(order);
    }

    /** Перевірка прав доступу */
    private void validateAccess(Order order, UUID employeeId) {
        User user = userRepository.findById(employeeId)
                .orElseThrow(() -> new com.epam.rd.autocode.spring.project.exception.EntityNotFoundException("User not found with id: " + employeeId));

        if (user.getRole() == UserRole.ADMIN) {
            return;
        }
        if (order.getEmployee() == null) {
            throw new AccessDeniedException("Order is not assigned to any employee yet");
        }

        if (!order.getEmployee().getId().equals(employeeId)) {
            throw new AccessDeniedException("You are not assigned to this order");
        }
    }
}
