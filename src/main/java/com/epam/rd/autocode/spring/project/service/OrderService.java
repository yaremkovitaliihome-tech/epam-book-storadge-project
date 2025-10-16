package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.request.OrderAdminRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.OrderStatusUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderBoardDTO;
import com.epam.rd.autocode.spring.project.dto.response.OrderResponseDTO;

import java.util.*;

public interface OrderService {

    List<OrderBoardDTO> getAllNotCreatedOrdersForBoard();

    List<OrderBoardDTO> getAllOrdersForBoard();

    List<OrderResponseDTO> getAllOrdersByStatus();

    OrderResponseDTO createOrder(OrderAdminRequestDTO order);

    OrderResponseDTO createOrderFromCart(UUID clientId);

    List<OrderResponseDTO> getAllOrdersByClientId(UUID userId);

    OrderResponseDTO getOrderById(UUID id);

    OrderResponseDTO updateOrderById(UUID id, OrderAdminRequestDTO order);

    OrderResponseDTO updateOrderStatus(UUID orderId, OrderStatusUpdateDTO statusDto, UUID employeeId);

    OrderResponseDTO assignEmployeeToOrder(UUID orderId, UUID employeeId);

}
