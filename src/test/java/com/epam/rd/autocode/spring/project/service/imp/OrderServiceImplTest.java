package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.OrderAdminRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.OrderStatusUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderBoardDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.exception.InvalidRequestException;
import com.epam.rd.autocode.spring.project.mapper.OrderMapper;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.BookItemService;
import com.epam.rd.autocode.spring.project.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceImplTest {

    private OrderRepository orderRepository;
    private BookItemService bookItemService;
    private UserRepository userRepository;
    private CartService cartService;
    private OrderMapper orderMapper;
    private BookRepository bookRepository;
    private BookItemRepository bookItemRepository;

    private OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        bookItemService = mock(BookItemService.class);
        userRepository = mock(UserRepository.class);
        cartService = mock(CartService.class);
        orderMapper = mock(OrderMapper.class);
        bookRepository = mock(BookRepository.class);
        bookItemRepository = mock(BookItemRepository.class);

        service = new OrderServiceImpl(
                orderRepository, bookItemService, userRepository, cartService, orderMapper, bookRepository, bookItemRepository
        );
    }

    // ------- getAllNotCreatedOrdersForBoard / getAllOrdersForBoard

    @Test
    void getAllNotCreatedOrdersForBoard_FiltersOutCreated() {
        Order created = new Order(); created.setStatus(OrderStatus.CREATED); created.setBookItems(List.of());
        Order processing = new Order(); processing.setStatus(OrderStatus.IN_PROGRESS); processing.setBookItems(List.of());
        when(orderRepository.findAll()).thenReturn(List.of(created, processing));

        List<OrderBoardDTO> result = service.getAllNotCreatedOrdersForBoard();

        assertEquals(1, result.size());
        assertEquals(OrderStatus.IN_PROGRESS, result.get(0).getStatus());
    }

    @Test
    void getAllOrdersForBoard_ReturnsOnlyCreated() {
        Order created = new Order(); created.setStatus(OrderStatus.CREATED); created.setBookItems(List.of());
        when(orderRepository.findAllByStatus(OrderStatus.CREATED)).thenReturn(List.of(created));

        List<OrderBoardDTO> result = service.getAllOrdersForBoard();

        assertEquals(1, result.size());
        assertEquals(OrderStatus.CREATED, result.get(0).getStatus());
    }

    // ------- getAllOrdersByStatus

    @Test
    void getAllOrdersByStatus_MapsWithOrderMapper() {
        Order o = new Order();
        when(orderRepository.findAllByStatus(OrderStatus.CREATED)).thenReturn(List.of(o));
        when(orderMapper.toDto(o)).thenReturn(new OrderResponseDTO());

        List<OrderResponseDTO> result = service.getAllOrdersByStatus();

        assertEquals(1, result.size());
        verify(orderMapper, times(1)).toDto(o);
    }

    // ------- getOrderById

    @Test
    void getOrderById_Found() {
        UUID id = UUID.randomUUID();
        Order o = new Order();
        when(orderRepository.findById(id)).thenReturn(Optional.of(o));
        when(orderMapper.toDto(o)).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.getOrderById(id);

        assertNotNull(dto);
    }

    @Test
    void getOrderById_NotFound_Throws() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.getOrderById(id));
    }

    // ------- getAllOrdersByClientId

    @Test
    void getAllOrdersByClientId_MapsList() {
        UUID clientId = UUID.randomUUID();
        Order o = new Order();
        when(orderRepository.findAllByClientId(clientId)).thenReturn(List.of(o));
        when(orderMapper.toDto(o)).thenReturn(new OrderResponseDTO());

        List<OrderResponseDTO> list = service.getAllOrdersByClientId(clientId);

        assertEquals(1, list.size());
        verify(orderMapper).toDto(o);
    }

    // ------- createOrder

    @Test
    void createOrder_Success_WithEmptyCart() {
        UUID clientId = UUID.randomUUID();
        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setClient(clientId);
        req.setStatus(OrderStatus.CREATED);
        req.setOrderDate(LocalDateTime.now());

        User client = new User(); client.setId(clientId);
        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));

        // збереження замовлення
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toDto(any(Order.class))).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.createOrder(req);

        assertNotNull(dto);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(bookItemRepository, never()).save(any(BookItem.class));
    }

    @Test
    void createOrder_Success_WithCartAndEmployee() {
        UUID clientId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        // використовуємо мок ItemSimpleDTO, щоб не тягнути справжній клас
        var itemDto = mock(com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO.class);
        when(itemDto.getBookId()).thenReturn(bookId);
        when(itemDto.getQuantity()).thenReturn(2);

        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setClient(clientId);
        req.setEmployee(empId);
        req.setOrderDate(LocalDateTime.now());
        req.setStatus(OrderStatus.CREATED);
        req.setCart(List.of(itemDto));

        User client = new User(); client.setId(clientId);
        User employee = new User(); employee.setId(empId); employee.setRole(UserRole.EMPLOYEE);
        Book book = new Book(); book.setId(bookId);

        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookItemRepository.existsByOrderIdAndBookId(any(), eq(bookId))).thenReturn(false);

        // перше save для Order вертає Order з id
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order saved = inv.getArgument(0);
            if (saved.getId() == null) saved.setId(UUID.randomUUID());
            return saved;
        });

        when(bookItemRepository.save(any(BookItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toDto(any(Order.class))).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.createOrder(req);

        assertNotNull(dto);
        verify(bookItemRepository, times(1)).save(any(BookItem.class));
    }

    @Test
    void createOrder_ClientNotFound_Throws() {
        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setClient(UUID.randomUUID());
        req.setOrderDate(LocalDateTime.now());
        req.setStatus(OrderStatus.CREATED);

        when(userRepository.findById(req.getClient())).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> service.createOrder(req));
    }

    @Test
    void createOrder_BookDuplicateInOrder_Throws() {
        UUID clientId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        var itemDto = mock(com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO.class);
        when(itemDto.getBookId()).thenReturn(bookId);
        when(itemDto.getQuantity()).thenReturn(1);

        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setClient(clientId);
        req.setOrderDate(LocalDateTime.now());
        req.setStatus(OrderStatus.CREATED);
        req.setCart(List.of(itemDto));

        User client = new User(); client.setId(clientId);
        Book book = new Book(); book.setId(bookId);

        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order saved = inv.getArgument(0);
            saved.setId(UUID.randomUUID());
            return saved;
        });
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookItemRepository.existsByOrderIdAndBookId(any(), eq(bookId))).thenReturn(true);

        assertThrows(EntityAlreadyExistsException.class, () -> service.createOrder(req));
    }

    // ------- createOrderFromCart

    @Test
    void createOrderFromCart_Success_ComputesTotalAndClearsCart() {
        UUID clientId = UUID.randomUUID();
        User client = new User(); client.setId(clientId); client.setEnabled(true);

        // мок CartResponseDTO та вкладеного BookResponseDTO
        com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO cartItem = new com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO();
        cartItem.setQuantity(3);

        var bookDto = mock(com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO.class);
        UUID bookId = UUID.randomUUID();
        when(bookDto.getId()).thenReturn(bookId);
        when(bookDto.getPrice()).thenReturn(BigDecimal.TEN); // 10 * 3 = 30
        cartItem.setBook(bookDto);

        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(cartService.getAllCartItemsByUserId(clientId)).thenReturn(List.of(cartItem));

        Book book = new Book(); book.setId(bookId); // для створення BookItem
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookItemRepository.existsByOrderIdAndBookId(any(), eq(bookId))).thenReturn(false);

        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            if (o.getId() == null) o.setId(UUID.randomUUID());
            return o;
        });
        when(bookItemRepository.save(any(BookItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderMapper.toDto(any(Order.class))).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.createOrderFromCart(clientId);

        assertNotNull(dto);
        // перевіряємо, що кошик очищено
        verify(cartService).deleteAllItemsByUserId(clientId);
    }

    @Test
    void createOrderFromCart_ClientDisabled_Throws() {
        UUID clientId = UUID.randomUUID();
        User client = new User(); client.setId(clientId); client.setEnabled(false);

        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));

        assertThrows(InvalidRequestException.class, () -> service.createOrderFromCart(clientId));
    }

    @Test
    void createOrderFromCart_EmptyCart_Throws() {
        UUID clientId = UUID.randomUUID();
        User client = new User(); client.setId(clientId); client.setEnabled(true);

        when(userRepository.findById(clientId)).thenReturn(Optional.of(client));
        when(cartService.getAllCartItemsByUserId(clientId)).thenReturn(Collections.emptyList());

        assertThrows(InvalidRequestException.class, () -> service.createOrderFromCart(clientId));
    }

    // ------- updateOrderById

    @Test
    void updateOrderById_Success_WithEmployeeAndCart() {
        UUID orderId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Order existing = new Order();
        existing.setId(orderId);

        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setEmployee(empId);
        req.setOrderDate(LocalDateTime.now());
        req.setPrice(BigDecimal.valueOf(123));
        req.setStatus(OrderStatus.IN_PROGRESS);

        var itemDto = mock(com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO.class);
        when(itemDto.getBookId()).thenReturn(bookId);
        when(itemDto.getQuantity()).thenReturn(2);
        req.setCart(List.of(itemDto));

        User employee = new User(); employee.setId(empId);
        Book book = new Book(); book.setId(bookId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(existing));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        doNothing().when(bookItemService).deleteAllItemsByOrderId(orderId);
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookItemRepository.existsByOrderIdAndBookId(orderId, bookId)).thenReturn(false);
        when(bookItemRepository.save(any(BookItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(existing)).thenReturn(existing);
        when(orderMapper.toDto(existing)).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.updateOrderById(orderId, req);

        assertNotNull(dto);
        assertEquals(OrderStatus.IN_PROGRESS, existing.getStatus());
        assertEquals(employee, existing.getEmployee());
        verify(bookItemService).deleteAllItemsByOrderId(orderId);
        verify(bookItemRepository).save(any(BookItem.class));
    }

    @Test
    void updateOrderById_NotFound_Throws() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.updateOrderById(id, new OrderAdminRequestDTO()));
    }

    @Test
    void updateOrderById_DuplicateBook_Throws() {
        UUID orderId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();

        Order existing = new Order();
        existing.setId(orderId);

        var itemDto = mock(com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO.class);
        when(itemDto.getBookId()).thenReturn(bookId);
        when(itemDto.getQuantity()).thenReturn(1);

        OrderAdminRequestDTO req = new OrderAdminRequestDTO();
        req.setCart(List.of(itemDto));

        when(orderRepository.findById(any())).thenReturn(Optional.of(existing));
        when(bookRepository.findById(any())).thenReturn(Optional.of(new Book()));
        doNothing().when(bookItemService).deleteAllItemsByOrderId(any());
        when(bookItemRepository.existsByOrderIdAndBookId(any(), any())).thenReturn(true);

        assertThrows(EntityAlreadyExistsException.class, () -> service.updateOrderById(orderId, req));

        verify(bookItemRepository).existsByOrderIdAndBookId(any(), any());
    }



    // ------- updateOrderStatus + validateAccess

    @Test
    void updateOrderStatus_Success_AdminBypass() {
        UUID orderId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        User admin = new User(); admin.setId(empId); admin.setRole(UserRole.ADMIN);

        Order order = new Order(); order.setId(orderId); order.setStatus(OrderStatus.CREATED);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(empId)).thenReturn(Optional.of(admin));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(new OrderResponseDTO());

        OrderStatusUpdateDTO s = new OrderStatusUpdateDTO();
        s.setStatus(OrderStatus.COMPLETED);

        OrderResponseDTO dto = service.updateOrderStatus(orderId, s, empId);

        assertNotNull(dto);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void updateOrderStatus_Unassigned_ThrowsAccessDenied() {
        UUID orderId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        User employee = new User(); employee.setId(empId); employee.setRole(UserRole.EMPLOYEE);
        Order order = new Order(); order.setId(orderId); order.setEmployee(null);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));

        OrderStatusUpdateDTO s = new OrderStatusUpdateDTO();
        s.setStatus(OrderStatus.IN_PROGRESS);

        assertThrows(AccessDeniedException.class, () -> service.updateOrderStatus(orderId, s, empId));
    }

    @Test
    void updateOrderStatus_WrongAssignee_ThrowsAccessDenied() {
        UUID orderId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        User employee = new User(); employee.setId(empId); employee.setRole(UserRole.EMPLOYEE);
        User another = new User(); another.setId(UUID.randomUUID());

        Order order = new Order(); order.setId(orderId); order.setEmployee(another);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));

        OrderStatusUpdateDTO s = new OrderStatusUpdateDTO();
        s.setStatus(OrderStatus.IN_PROGRESS);

        assertThrows(AccessDeniedException.class, () -> service.updateOrderStatus(orderId, s, empId));
    }

    // ------- assignEmployeeToOrder

    @Test
    void assignEmployeeToOrder_Success() {
        UUID orderId = UUID.randomUUID();
        UUID empId = UUID.randomUUID();

        Order order = new Order(); order.setId(orderId);
        User employee = new User(); employee.setId(empId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(empId)).thenReturn(Optional.of(employee));
        when(orderRepository.save(order)).thenReturn(order);
        when(orderMapper.toDto(order)).thenReturn(new OrderResponseDTO());

        OrderResponseDTO dto = service.assignEmployeeToOrder(orderId, empId);

        assertNotNull(dto);
        assertEquals(employee, order.getEmployee());
    }

    @Test
    void assignEmployeeToOrder_OrderNotFound_Throws() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.assignEmployeeToOrder(orderId, UUID.randomUUID()));
    }

    @Test
    void assignEmployeeToOrder_EmployeeNotFound_Throws() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order(); order.setId(orderId);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));
        when(userRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> service.assignEmployeeToOrder(orderId, UUID.randomUUID()));
    }
}
