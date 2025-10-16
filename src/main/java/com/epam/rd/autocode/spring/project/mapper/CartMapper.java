package com.epam.rd.autocode.spring.project.mapper;

import com.epam.rd.autocode.spring.project.dto.request.CartRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO;
import com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Cart;
import com.epam.rd.autocode.spring.project.model.User;
import org.springframework.stereotype.Component;

@Component
public class CartMapper {

    public Cart toEntity(CartRequestDTO dto, User user, Book book) {
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setBook(book);
        cart.setQuantity(dto.getQuantity());
        return cart;
    }

    public CartResponseDTO toDto(Cart entity) {
        CartResponseDTO dto = new CartResponseDTO();
        dto.setId(entity.getId());
        dto.setQuantity(entity.getQuantity());
        dto.setUser(entity.getUser().getId());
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
}
