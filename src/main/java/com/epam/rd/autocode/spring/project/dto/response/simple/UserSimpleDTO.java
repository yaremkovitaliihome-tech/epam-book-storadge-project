package com.epam.rd.autocode.spring.project.dto.response.simple;

import lombok.Data;

import java.util.UUID;

@Data
public class UserSimpleDTO {
    private UUID id;
    private String name;
    private String email;
}
