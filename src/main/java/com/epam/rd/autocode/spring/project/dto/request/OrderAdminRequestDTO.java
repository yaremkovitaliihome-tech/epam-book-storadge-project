package com.epam.rd.autocode.spring.project.dto.request;

import com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderAdminRequestDTO {


    @NotNull
    private UUID client;
    private UUID employee;
    @NotNull
    private LocalDateTime orderDate;
    private BigDecimal price;
    private List<ItemSimpleDTO> cart;
    @NotNull
    private OrderStatus status;
}
