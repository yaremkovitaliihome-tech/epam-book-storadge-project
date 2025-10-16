package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.BookRequestDTO;
import com.epam.rd.autocode.spring.project.dto.response.BookResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.specification.BookSpecification;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    public Page<BookResponseDTO> getAllBooks(
            int page,
            String search,
            List<String> genres,
            List<String> ageGroups,
            List<String> languages,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        int size = 6;
        Pageable pageable = PageRequest.of(page, size);
        Specification<Book> spec = Specification.where(null);

        if (search != null && !search.isBlank()) {
            spec = spec.and(BookSpecification.nameContains(search));
        }
        if (genres != null && !genres.isEmpty()) {
            spec = spec.and(BookSpecification.genreIn(genres));
        }
        if (ageGroups != null && !ageGroups.isEmpty()) {
            spec = spec.and(BookSpecification.ageGroupIn(ageGroups));
        }
        if (languages != null && !languages.isEmpty()) {
            spec = spec.and(BookSpecification.languageIn(languages));
        }
        if (minPrice != null || maxPrice != null) {
            spec = spec.and(BookSpecification.priceBetween(minPrice, maxPrice));
        }
        return bookRepository.findAll(spec, pageable)
                .map(b -> modelMapper.map(b, BookResponseDTO.class));
    }

    @Override
    public BookResponseDTO getBookById(UUID id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + id));
        return modelMapper.map(book, BookResponseDTO.class);
    }

    @Override
    public BookResponseDTO updateBookById(UUID id, BookRequestDTO bookDto) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + id));

        modelMapper.map(bookDto, existing); // просто оновлюємо поля
        Book updated = bookRepository.save(existing);
        return modelMapper.map(updated, BookResponseDTO.class);
    }

    public void deleteBookById(UUID id){
        if(!bookRepository.existsById(id)){
            throw new EntityNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    public BookResponseDTO createBook(BookRequestDTO bookDto){
        if(bookRepository.existsByNameAndAuthorAndPublicationDate(bookDto.getName(), bookDto.getAuthor(), bookDto.getPublicationDate())) {
            throw new EntityAlreadyExistsException("This book already exist");
        }
        Book book = modelMapper.map(bookDto, Book.class);
        Book saved = bookRepository.save(book);
        return modelMapper.map(saved, BookResponseDTO.class);
    }


}
