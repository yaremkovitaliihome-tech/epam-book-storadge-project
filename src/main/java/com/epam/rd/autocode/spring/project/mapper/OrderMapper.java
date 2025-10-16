package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.response.OrderResponseDTO;
import com.epam.rd.autocode.spring.project.dto.response.simple.ItemSimpleDTO;
import com.epam.rd.autocode.spring.project.dto.response.simple.UserSimpleDTO;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponseDTO toDto(Order entity) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(entity.getId());
        dto.setOrderDate(entity.getOrderDate());
        dto.setPrice(entity.getPrice());
        dto.setStatus(entity.getStatus());

        if (entity.getClient() != null) {
            dto.setClient(toUserSimple(entity.getClient()));
        }

        if (entity.getEmployee() != null) {
            dto.setEmployee(toUserSimple(entity.getEmployee()));
        }

        if (entity.getBookItems() != null) {
            List<ItemSimpleDTO> items = entity.getBookItems().stream()
                    .map(this::toItemSimple)
                    .collect(Collectors.toList());
            dto.setCart(items);
        }

        return dto;
    }

    private UserSimpleDTO toUserSimple(User user) {
        UserSimpleDTO dto = new UserSimpleDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        return dto;
    }

    private ItemSimpleDTO toItemSimple(BookItem bookItem) {
        ItemSimpleDTO dto = new ItemSimpleDTO();
        dto.setBookId(bookItem.getBook().getId());
        dto.setBookName(bookItem.getBook().getName());
        dto.setPrice(bookItem.getBook().getPrice());
        dto.setQuantity(bookItem.getQuantity());
        return dto;
    }
}
