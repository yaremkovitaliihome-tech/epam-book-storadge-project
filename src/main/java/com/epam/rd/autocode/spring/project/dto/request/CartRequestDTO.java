package com.epam.rd.autocode.spring.project.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CartRequestDTO {

    @NotNull
    private UUID bookId;
    @NotNull
    @Min(1)
    private Integer quantity;

}
