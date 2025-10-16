package com.epam.rd.autocode.spring.project.dto.response;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderBoardDTO {

    private UUID orderId;

    private String clientName;
    private String clientEmail;
    private String clientPhone;

    private String employeeName;
    private String employeeEmail;

    private List<BookInfo> books;

    private BigDecimal totalPrice;
    private LocalDateTime orderDate;

    private OrderStatus status;

    @Data
    public static class BookInfo {
        private UUID bookId;
        private UUID bookItemId;
        private String name;
        private BigDecimal price;
        private Integer quantity;
    }
}
