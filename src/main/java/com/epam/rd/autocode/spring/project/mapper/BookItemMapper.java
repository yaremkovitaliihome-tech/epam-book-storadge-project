package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.request.BookItemRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookItemResponseDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO;
import com.epam.rd.autocode.spring.project.model.*;
import org.springframework.stereotype.Component;

@Component
public class BookItemMapper {
    public BookItem toEntityFromRequest(BookItemRequestDTO dto, Order order, Book book) {
        BookItem item = new BookItem();
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(dto.getQuantity());
        return item;
    }

    public BookItem toEntityFromResponse(BookItemResponseDTO dto, Order order, Book book) {
        BookItem item = new BookItem();
        item.setOrder(order);
        item.setBook(book);
        item.setQuantity(dto.getQuantity());
        return item;
    }

    public BookItemResponseDTO toResponseDto(BookItem entity) {
        BookItemResponseDTO dto = new BookItemResponseDTO();
        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setOrder(entity.getOrder().getId());
        Book book = entity.getBook();
        if (book != null) {
            BookResponseDTO bookDto = new BookResponseDTO();
            bookDto.setId(book.getId());
            bookDto.setName(book.getName());
            bookDto.setGenre(book.getGenre());
            bookDto.setAgeGroup(book.getAgeGroup());
            bookDto.setPrice(book.getPrice());
            bookDto.setPublicationDate(book.getPublicationDate());
            bookDto.setAuthor(book.getAuthor());
            bookDto.setPages(book.getPages());
            bookDto.setCharacteristics(book.getCharacteristics());
            bookDto.setDescription(book.getDescription());
            bookDto.setLanguage(book.getLanguage());
            dto.setBook(bookDto);
        }
        return dto;
    }
    public BookItemRequestDTO toRequestDto(BookItem entity) {
        BookItemRequestDTO dto = new BookItemRequestDTO();
        dto.setQuantity(entity.getQuantity());
        dto.setOrder(entity.getOrder().getId());
        dto.setBook(entity.getBook().getId());
        return dto;
    }
}
