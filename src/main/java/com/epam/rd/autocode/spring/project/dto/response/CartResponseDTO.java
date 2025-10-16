package com.epam.rd.autocode.spring.project.dto.response;

import lombok.Data;

import java.util.UUID;

@Data
public class CartResponseDTO {

    private UUID id;
    private UUID user;
    private BookResponseDTO book;
    private Integer quantity;
}
