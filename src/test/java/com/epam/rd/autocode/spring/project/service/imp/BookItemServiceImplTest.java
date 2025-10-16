package com.epam.rd.autocode.spring.project.service.imp;

import com.epam.rd.autocode.spring.project.dto.request.BookItemRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookItemResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.mapper.BookItemMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.BookItemServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookItemServiceImplTest {

    private BookItemRepository bookItemRepository;
    private OrderRepository orderRepository;
    private BookRepository bookRepository;
    private UserRepository userRepository;
    private BookItemMapper bookItemMapper;
    private BookItemServiceImpl service;

    @BeforeEach
    void setUp() {
        bookItemRepository = mock(BookItemRepository.class);
        orderRepository = mock(OrderRepository.class);
        bookRepository = mock(BookRepository.class);
        userRepository = mock(UserRepository.class);
        bookItemMapper = mock(BookItemMapper.class);
        service = new BookItemServiceImpl(bookItemRepository, orderRepository, bookRepository, userRepository, bookItemMapper);
    }

    @Test
    void getItemsByAcceptedEmployee_Admin_ReturnsAllItems() {
        UUID empId = UUID.randomUUID();
        User admin = new User();
        admin.setRole(UserRole.ADMIN);

        BookItem item = new BookItem();
        BookItemResponseDTO dto = new BookItemResponseDTO();

        when(userRepository.findById(empId)).thenReturn(Optional.of(admin));
        when(bookItemRepository.findAll()).thenReturn(List.of(item));
        when(bookItemMapper.toResponseDto(item)).thenReturn(dto);

        List<BookItemResponseDTO> result = service.getItemsByAcceptedEmployee(UUID.randomUUID(), empId);

        assertEquals(1, result.size());
        verify(bookItemRepository).findAll();
    }

    @Test
    void getItemsByAcceptedEmployee_EmployeeWithAccess_ReturnsList() {
        UUID empId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        User employee = new User();
        employee.setId(empId);
        employee.setRole(UserRole.EMPLOYEE);

        Order order = new Order();
        order.setId(orderId);
        order.setEmployee(employee);

        BookItem item = new BookItem();
        BookItemResponseDTO dto = new BookItemResponseDTO();

        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(bookItemRepository.findAllByOrderId(orderId)).thenReturn(List.of(item));
        when(bookItemMapper.toResponseDto(item)).thenReturn(dto);

        List<BookItemResponseDTO> result = service.getItemsByAcceptedEmployee(orderId, empId);

        assertEquals(1, result.size());
        verify(bookItemRepository).findAllByOrderId(orderId);
    }

    @Test
    void createItem_Success() {
        UUID empId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        BookItemRequestDTO dto = new BookItemRequestDTO();
        dto.setOrder(orderId);
        dto.setBook(bookId);
        dto.setQuantity(3);

        User employee = new User();
        employee.setId(empId);
        employee.setRole(UserRole.EMPLOYEE);

        Order order = new Order();
        order.setId(orderId);
        order.setEmployee(employee);
        order.setPrice(BigDecimal.ZERO);

        Book book = new Book();
        book.setId(bookId);
        book.setPrice(BigDecimal.TEN);

        BookItem item = new BookItem();
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(3);

        BookItemResponseDTO response = new BookItemResponseDTO();

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(bookItemRepository.save(any(BookItem.class))).thenReturn(item);
        when(bookItemRepository.findAllByOrderId(orderId)).thenReturn(List.of(item));
        when(bookItemMapper.toResponseDto(item)).thenReturn(response);

        BookItemResponseDTO result = service.createItem(dto, empId);

        assertNotNull(result);
        verify(bookItemRepository).save(any(BookItem.class));
        verify(orderRepository).save(order);
    }

    @Test
    void updateQuantityById_Success() {
        UUID empId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        User employee = new User();
        employee.setId(empId);
        employee.setRole(UserRole.EMPLOYEE);

        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setEmployee(employee);

        Book book = new Book();
        book.setPrice(BigDecimal.valueOf(20));

        BookItem item = new BookItem();
        item.setId(itemId);
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(2);

        QuantityUpdateDTO dto = new QuantityUpdateDTO();
        dto.setQuantity(5);

        when(bookItemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(bookItemRepository.findAllByOrderId(order.getId())).thenReturn(List.of(item));
        when(bookItemMapper.toResponseDto(item)).thenReturn(new BookItemResponseDTO());

        BookItemResponseDTO result = service.updateQuantityById(itemId, dto, empId);

        assertNotNull(result);
        verify(bookItemRepository).save(item);
        verify(orderRepository).save(order);
        assertEquals(BigDecimal.valueOf(100), order.getPrice());
    }

    @Test
    void deleteItemById_Success() {
        UUID empId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        User employee = new User();
        employee.setId(empId);
        employee.setRole(UserRole.EMPLOYEE);

        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setEmployee(employee);

        Book book = new Book();
        book.setPrice(BigDecimal.TEN);

        BookItem item = new BookItem();
        item.setId(itemId);
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(1);

        when(bookItemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(bookItemRepository.findAllByOrderId(order.getId())).thenReturn(Collections.emptyList());

        service.deleteItemById(itemId, empId);

        verify(bookItemRepository).delete(item);
        verify(orderRepository).save(order);
        assertEquals(BigDecimal.ZERO, order.getPrice());
    }

    @Test
    void deleteAllItemsByOrderId_Success() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.existsById(orderId)).thenReturn(true);

        service.deleteAllItemsByOrderId(orderId);

        verify(bookItemRepository).deleteAllByOrderId(orderId);
    }

    @Test
    void deleteAllItemsByOrderId_NotFound_ThrowsException() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.existsById(orderId)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> service.deleteAllItemsByOrderId(orderId));
    }
    @Test
    void validateAccess_ThrowsAccessDenied_WhenOrderUnassigned() {
        UUID empId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();

        User employee = new User();
        employee.setId(empId);
        employee.setRole(UserRole.EMPLOYEE);

        Order order = new Order(); // немає employee — отже, буде AccessDeniedException
        order.setId(UUID.randomUUID());

        BookItem item = new BookItem();
        item.setId(itemId);
        item.setOrder(order);

        QuantityUpdateDTO dto = new QuantityUpdateDTO();
        dto.setQuantity(2);

        when(bookItemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));

        assertThrows(AccessDeniedException.class, () -> service.updateQuantityById(itemId, dto, empId));
    }

}
