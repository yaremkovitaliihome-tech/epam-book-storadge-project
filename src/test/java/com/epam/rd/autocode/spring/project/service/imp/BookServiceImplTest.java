package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.BookRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceImplTest {

    private BookRepository bookRepository;
    private ModelMapper modelMapper;
    private BookServiceImpl bookService;

    @BeforeEach
    void setUp() {
        bookRepository = mock(BookRepository.class);
        modelMapper = mock(ModelMapper.class);
        bookService = new BookServiceImpl(bookRepository, modelMapper);
    }

    @Test
    void getAllBooks_ReturnsPagedBooks() {
        Book book = new Book();
        BookResponseDTO dto = new BookResponseDTO();
        Page<Book> page = new PageImpl<>(List.of(book));

        when(bookRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        when(modelMapper.map(book, BookResponseDTO.class)).thenReturn(dto);

        Page<BookResponseDTO> result = bookService.getAllBooks(
                0, null, null, null, null, null, null);

        assertEquals(1, result.getContent().size());
        verify(bookRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getBookById_Found_ReturnsDto() {
        UUID id = UUID.randomUUID();
        Book book = new Book();
        BookResponseDTO dto = new BookResponseDTO();

        when(bookRepository.findById(id)).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookResponseDTO.class)).thenReturn(dto);

        BookResponseDTO result = bookService.getBookById(id);

        assertNotNull(result);
        verify(bookRepository).findById(id);
    }

    @Test
    void getBookById_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(bookRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> bookService.getBookById(id));
    }

    @Test
    void updateBookById_Success() {
        UUID id = UUID.randomUUID();
        BookRequestDTO dto = new BookRequestDTO();
        Book existing = new Book();
        Book updated = new Book();
        BookResponseDTO response = new BookResponseDTO();

        when(bookRepository.findById(id)).thenReturn(Optional.of(existing));
        when(bookRepository.save(existing)).thenReturn(updated);
        when(modelMapper.map(updated, BookResponseDTO.class)).thenReturn(response);

        BookResponseDTO result = bookService.updateBookById(id, dto);

        assertNotNull(result);
        verify(modelMapper).map(dto, existing);
    }

    @Test
    void updateBookById_NotFound_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(bookRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> bookService.updateBookById(id, new BookRequestDTO()));
    }

    @Test
    void deleteBookById_Exists_Deletes() {
        UUID id = UUID.randomUUID();
        when(bookRepository.existsById(id)).thenReturn(true);

        bookService.deleteBookById(id);

        verify(bookRepository).deleteById(id);
    }

    @Test
    void deleteBookById_NotExists_ThrowsException() {
        UUID id = UUID.randomUUID();
        when(bookRepository.existsById(id)).thenReturn(false);
        assertThrows(EntityNotFoundException.class, () -> bookService.deleteBookById(id));
    }

    @Test
    void createBook_Success() {
        BookRequestDTO dto = new BookRequestDTO();
        dto.setName("Test");
        dto.setAuthor("Author");
        dto.setPublicationDate(LocalDate.now());
        dto.setPrice(BigDecimal.TEN);
        dto.setGenre("Fiction");
        dto.setAgeGroup(AgeGroup.ADULT);
        dto.setLanguage(Language.ENGLISH);
        dto.setPages(100);

        Book book = new Book();
        Book saved = new Book();
        BookResponseDTO response = new BookResponseDTO();

        when(bookRepository.existsByNameAndAuthorAndPublicationDate(dto.getName(), dto.getAuthor(), dto.getPublicationDate()))
                .thenReturn(false);
        when(modelMapper.map(dto, Book.class)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(saved);
        when(modelMapper.map(saved, BookResponseDTO.class)).thenReturn(response);

        BookResponseDTO result = bookService.createBook(dto);

        assertNotNull(result);
        verify(bookRepository).save(book);
    }

    @Test
    void createBook_AlreadyExists_ThrowsException() {
        BookRequestDTO dto = new BookRequestDTO();
        dto.setName("Book");
        dto.setAuthor("Author");
        dto.setPublicationDate(LocalDate.now());
        when(bookRepository.existsByNameAndAuthorAndPublicationDate(dto.getName(), dto.getAuthor(), dto.getPublicationDate()))
                .thenReturn(true);

        assertThrows(EntityAlreadyExistsException.class, () -> bookService.createBook(dto));
    }

    @Test
    void getAllBooks_WithFilters_CallsSpecification() {
        Page<Book> emptyPage = new PageImpl<>(Collections.emptyList());

        when(bookRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(emptyPage);

        bookService.getAllBooks(
                0,
                "test",
                List.of("genre1"),
                List.of("ADULT"),
                List.of("ENGLISH"),
                BigDecimal.ONE,
                BigDecimal.TEN
        );

        verify(bookRepository).findAll(any(Specification.class), any(Pageable.class));
    }

}
