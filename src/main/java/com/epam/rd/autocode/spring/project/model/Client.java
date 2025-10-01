package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "clients")
@NoArgsConstructor
@Getter
@Setter
public class Client extends User {

    public Client(Long id,
                  String email,
                  String password,
                  String name,
                  BigDecimal balance) {
        super(id, email, password, name);
        this.balance = balance;
    }

    private BigDecimal balance;
}
