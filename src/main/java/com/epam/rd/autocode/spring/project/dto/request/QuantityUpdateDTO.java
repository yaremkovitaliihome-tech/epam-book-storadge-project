package com.epam.rd.autocode.spring.project.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuantityUpdateDTO {
    @Min(1)
    @NotNull
    private Integer quantity;
}
