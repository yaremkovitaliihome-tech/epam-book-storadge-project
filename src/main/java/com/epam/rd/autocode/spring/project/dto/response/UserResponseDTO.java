package com.epam.rd.autocode.spring.project.dto.response;

import com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO;
import com.epam.rd.autocode.spring.project.model.enums.UserRole;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class    UserResponseDTO {

    private UUID id;
    private String email;
    private String name;
    private String phone;
    private BigDecimal balance;
    private UserRole role;
    private Boolean enabled;
    private List<ItemSimpleDTO> cart;

}
