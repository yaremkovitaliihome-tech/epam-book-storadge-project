package com.epam.rd.autocode.spring.project.dto.response.simple;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class ItemSimpleDTO {
    private UUID bookId;
    private String bookName;
    private BigDecimal price;
    private int quantity;
}
