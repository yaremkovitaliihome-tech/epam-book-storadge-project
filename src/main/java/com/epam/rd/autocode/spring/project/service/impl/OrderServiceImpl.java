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
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookItemService bookItemService;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final OrderMapper orderMapper;
    private final BookRepository bookRepository;
    private final BookItemRepository bookItemRepository;


    @Override
    public List<OrderBoardDTO> getAllNotCreatedOrdersForBoard() {
        return orderRepository.findAll().stream()
                .filter(order -> order.getStatus() != OrderStatus.CREATED)
                .map(this::mapToOrderBoardDTO)
                .toList();
    }

    @Override
    public List<OrderBoardDTO> getAllOrdersForBoard() {
        return orderRepository.findAllByStatus(OrderStatus.CREATED)
                .stream()
                .map(this::mapToOrderBoardDTO)
                .toList();
    }

    private OrderBoardDTO mapToOrderBoardDTO(Order order) {
        OrderBoardDTO dto = new OrderBoardDTO();
        dto.setOrderId(order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setTotalPrice(order.getPrice());
        dto.setStatus(order.getStatus());

        User client = order.getClient();
        if (client != null) {
            dto.setClientName(client.getName());
            dto.setClientEmail(client.getEmail());
            dto.setClientPhone(client.getPhone());
        }

        User employee = order.getEmployee();
        if (employee != null) {
            dto.setEmployeeName(employee.getName());
            dto.setEmployeeEmail(employee.getEmail());
        }

        List<OrderBoardDTO.BookInfo> books = order.getBookItems().stream()
                .map(this::mapToBookInfo)
                .toList();
        dto.setBooks(books);


        return dto;
    }

    private OrderBoardDTO.BookInfo mapToBookInfo(BookItem bookItem) {
        OrderBoardDTO.BookInfo biDto = new OrderBoardDTO.BookInfo();
        Book book = bookItem.getBook();
        if (book != null) {
            biDto.setBookItemId(bookItem.getId());
            biDto.setBookId(book.getId());
            biDto.setName(book.getName());
            biDto.setPrice(book.getPrice());
        }
        biDto.setQuantity(bookItem.getQuantity());
        return biDto;
    }


    @Override
    public List<OrderResponseDTO> getAllOrdersByStatus() {
        return orderRepository.findAllByStatus(OrderStatus.CREATED)
                .stream()
                .map(order -> orderMapper.toDto(order))
                .toList();
    }

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderAdminRequestDTO orderDto) {
        var client = userRepository.findById(orderDto.getClient())
                .orElseThrow(() -> new EntityNotFoundException("Client not found"));

        User employee = null;
        if (orderDto.getEmployee() != null) {
            employee = userRepository.findById(orderDto.getEmployee())
                    .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
        }

        Order order = new Order();
        order.setClient(client);
        order.setEmployee(employee);
        order.setOrderDate(orderDto.getOrderDate() != null ? orderDto.getOrderDate() : LocalDateTime.now());
        order.setPrice(orderDto.getPrice() != null ? orderDto.getPrice() : BigDecimal.ZERO);
        order.setStatus(orderDto.getStatus());
        order.setBookItems(List.of());

        var saved = orderRepository.save(order);

        if (orderDto.getCart() != null && !orderDto.getCart().isEmpty()) {
            var items = new ArrayList<BookItem>();
            for (var dto : orderDto.getCart()) {
                var book = bookRepository.findById(dto.getBookId())
                        .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + dto.getBookId()));
                if (bookItemRepository.existsByOrderIdAndBookId(saved.getId(), book.getId())) {
                    throw new EntityAlreadyExistsException("This bookItem already exist");
                }
                var bookItem = new BookItem();
                bookItem.setOrder(saved);
                bookItem.setBook(book);
                bookItem.setQuantity(dto.getQuantity());
                var created = bookItemRepository.save(bookItem);
                items.add(created);
            }
            saved.setBookItems(items);
        }

        return orderMapper.toDto(saved);
    }

    @Override
    @Transactional
    public OrderResponseDTO createOrderFromCart(UUID clientId) {
        var client = userRepository.findById(clientId)
                .orElseThrow(() -> new InvalidRequestException("Client not found"));

        if (Boolean.FALSE.equals(client.getEnabled())) {
            throw new InvalidRequestException("Client is disabled");
        }

        var cartItems = cartService.getAllCartItemsByUserId(clientId);
        if (cartItems.isEmpty()) {
            throw new InvalidRequestException("Cart is empty");
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        for (var item : cartItems) {
            BigDecimal itemTotal = item.getBook()
                    .getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            totalPrice = totalPrice.add(itemTotal);
        }

        var order = new Order();
        order.setClient(client);
        order.setOrderDate(LocalDateTime.now());
        order.setPrice(totalPrice);
        order.setBookItems(List.of());

        var saved = orderRepository.save(order);

        var newItems = new ArrayList<BookItem>(cartItems.size());
        for (var ci : cartItems) {
            var bi = new BookItem();
            bi.setOrder(saved);
            Book book = bookRepository.findById(ci.getBook().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + ci.getBook().getId()));
            if (bookItemRepository.existsByOrderIdAndBookId(saved.getId(), book.getId())) {
                throw new EntityAlreadyExistsException("This bookItem already exist");
            }
            bi.setBook(book);
            bi.setQuantity(ci.getQuantity());
            var created = bookItemRepository.save(bi);
            newItems.add(created);
        }

        cartService.deleteAllItemsByUserId(clientId);

        saved.setBookItems(newItems);
        return orderMapper.toDto(saved);
    }

    @Override
    public List<OrderResponseDTO> getAllOrdersByClientId(UUID userId) {
        return orderRepository.findAllByClientId(userId)
                .stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    public OrderResponseDTO getOrderById(UUID id) {
        var order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO updateOrderById(UUID id, OrderAdminRequestDTO orderDto) {
        Order existing = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));

        if (orderDto.getOrderDate() != null) existing.setOrderDate(orderDto.getOrderDate());
        if (orderDto.getPrice() != null) existing.setPrice(orderDto.getPrice());
        if (orderDto.getStatus() != null) existing.setStatus(orderDto.getStatus());

        if (orderDto.getEmployee() != null) {
            User employee = userRepository.findById(orderDto.getEmployee())
                    .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
            existing.setEmployee(employee);
        }

        if (orderDto.getCart() != null) {
            bookItemService.deleteAllItemsByOrderId(id);
            var newItems = new ArrayList<BookItem>();
            for (var dto : orderDto.getCart()) {
                var book = bookRepository.findById(dto.getBookId())
                        .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + dto.getBookId()));
                if (bookItemRepository.existsByOrderIdAndBookId(existing.getId(), book.getId())) {
                    throw new EntityAlreadyExistsException("This bookItem already exist");
                }
                var item = new BookItem();
                item.setOrder(existing);
                item.setBook(book);
                item.setQuantity(dto.getQuantity());
                var created = bookItemRepository.save(item);
                newItems.add(created);
            }
            existing.setBookItems(newItems);
        }

        return orderMapper.toDto(orderRepository.save(existing));
    }

    @Override
    public OrderResponseDTO updateOrderStatus(UUID orderId, OrderStatusUpdateDTO statusDto, UUID employeeId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        validateAccess(order, employeeId);
        order.setStatus(statusDto.getStatus());
        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    public OrderResponseDTO assignEmployeeToOrder(UUID orderId, UUID employeeId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + orderId));
        User employee = userRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found with id: " + employeeId));
        order.setEmployee(employee);
        return orderMapper.toDto(orderRepository.save(order));
    }

    private void validateAccess(Order order, UUID employeeId) {
        User user = userRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + employeeId));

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
