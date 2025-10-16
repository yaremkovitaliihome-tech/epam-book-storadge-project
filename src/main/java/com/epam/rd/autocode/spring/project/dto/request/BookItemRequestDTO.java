package com.epam.rd.autocode.spring.project.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class BookItemRequestDTO {

    @NotNull
    private UUID order;
    @NotNull
    private UUID book;
    @NotNull
    @Min(1)
    private Integer quantity;
}
