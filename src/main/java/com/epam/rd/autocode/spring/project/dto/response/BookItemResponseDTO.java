package com.epam.rd.autocode.spring.project.dto.response;

import lombok.Data;

import java.util.UUID;

@Data
public class BookItemResponseDTO {
    private UUID id;
    private UUID order;
    private BookResponseDTO book;
    private Integer quantity;
}
