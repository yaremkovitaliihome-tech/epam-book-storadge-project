package com.epam.rd.autocode.spring.project.dto.response;

import com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO;
import com.epam.rd.autocode.spring.project.dto.response.simple.UserSimpleDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderResponseDTO {
    private UUID id;
    private UserSimpleDTO client;
    private UserSimpleDTO employee;
    private LocalDateTime orderDate;
    private BigDecimal price;
    private List<ItemSimpleDTO> cart;
    private OrderStatus status;
}
