package com.epam.rd.autocode.spring.project.service;


import com.epam.rd.autocode.spring.project.dto.request.BookRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface BookService {

    Page<BookResponseDTO> getAllBooks(
                                      int page,
                                      String search,
                                      List<String> genres,
                                      List<String> ageGroups,
                                      List<String> languages,
                                      BigDecimal minPrice,
                                      BigDecimal maxPrice
    );

    BookResponseDTO getBookById(UUID id);

    BookResponseDTO updateBookById(UUID id, BookRequestDTO book);

    void deleteBookById(UUID id);

    BookResponseDTO createBook(BookRequestDTO book);
}
