package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.request.CartRequestDTO;
import com.epam.rd.autocode.spring.project.dto.request.QuantityUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.response.CartResponseDTO;
import com.epam.rd.autocode.spring.project.exception.EntityAlreadyExistsException;
import com.epam.rd.autocode.spring.project.exception.EntityNotFoundException;
import com.epam.rd.autocode.spring.project.exception.InvalidRequestException;
import com.epam.rd.autocode.spring.project.mapper.CartMapper;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Cart;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.CartRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceImplTest {

    private CartRepository cartRepository;
    private UserRepository userRepository;
    private BookRepository bookRepository;
    private ModelMapper modelMapper;
    private CartMapper cartMapper;
    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartRepository = mock(CartRepository.class);
        userRepository = mock(UserRepository.class);
        bookRepository = mock(BookRepository.class);
        modelMapper = mock(ModelMapper.class);
        cartMapper = mock(CartMapper.class);
        cartService = new CartServiceImpl(cartRepository, userRepository, bookRepository, modelMapper, cartMapper);
    }

    @Test
    void getAllCartItemsByUserId_ReturnsList() {
        UUID userId = UUID.randomUUID();
        Cart cart = new Cart();
        CartResponseDTO dto = new CartResponseDTO();

        when(cartRepository.findAllByUserId(userId)).thenReturn(List.of(cart));
        when(cartMapper.toDto(cart)).thenReturn(dto);

        List<CartResponseDTO> result = cartService.getAllCartItemsByUserId(userId);

        assertEquals(1, result.size());
        verify(cartRepository).findAllByUserId(userId);
    }

    @Test
    void createItem_Success() {
        UUID userId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        CartRequestDTO dto = new CartRequestDTO();
        dto.setBookId(bookId);
        dto.setQuantity(2);

        User user = new User();
        user.setId(userId);
        Book book = new Book();
        book.setId(bookId);
        Cart cart = new Cart();
        Cart saved = new Cart();
        CartResponseDTO response = new CartResponseDTO();

        when(cartRepository.existsByUserIdAndBookId(userId, bookId)).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(cartMapper.toEntity(dto, user, book)).thenReturn(cart);
        when(cartRepository.save(cart)).thenReturn(saved);
        when(cartMapper.toDto(saved)).thenReturn(response);

        CartResponseDTO result = cartService.createItem(userId, dto);

        assertNotNull(result);
        verify(cartRepository).save(cart);
    }

    @Test
    void createItem_AlreadyExists_ThrowsException() {
        UUID userId = UUID.randomUUID();
        CartRequestDTO dto = new CartRequestDTO();
        dto.setBookId(UUID.randomUUID());
        when(cartRepository.existsByUserIdAndBookId(userId, dto.getBookId())).thenReturn(true);

        assertThrows(EntityAlreadyExistsException.class, () -> cartService.createItem(userId, dto));
    }

    @Test
    void createItem_UserNotFound_ThrowsException() {
        UUID userId = UUID.randomUUID();
        CartRequestDTO dto = new CartRequestDTO();
        dto.setBookId(UUID.randomUUID());

        when(cartRepository.existsByUserIdAndBookId(userId, dto.getBookId())).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> cartService.createItem(userId, dto));
    }

    @Test
    void createItem_BookNotFound_ThrowsException() {
        UUID userId = UUID.randomUUID();
        UUID bookId = UUID.randomUUID();
        CartRequestDTO dto = new CartRequestDTO();
        dto.setBookId(bookId);

        when(cartRepository.existsByUserIdAndBookId(userId, bookId)).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(new User()));
        when(bookRepository.findById(bookId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> cartService.createItem(userId, dto));
    }

    @Test
    void updateQuantityById_Success() {
        UUID cartId = UUID.randomUUID();
        QuantityUpdateDTO quantity = new QuantityUpdateDTO();
        quantity.setQuantity(5);

        Cart cart = new Cart();
        Cart updated = new Cart();
        CartResponseDTO response = new CartResponseDTO();

        when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(cart)).thenReturn(updated);
        when(cartMapper.toDto(updated)).thenReturn(response);

        CartResponseDTO result = cartService.updateQuantityById(cartId, quantity);

        assertNotNull(result);
        verify(cartRepository).save(cart);
    }

    @Test
    void updateQuantityById_LessThanOne_ThrowsInvalidRequest() {
        QuantityUpdateDTO dto = new QuantityUpdateDTO();
        dto.setQuantity(0);
        assertThrows(InvalidRequestException.class, () -> cartService.updateQuantityById(UUID.randomUUID(), dto));
    }

    @Test
    void updateQuantityById_NotFound_ThrowsEntityNotFound() {
        QuantityUpdateDTO dto = new QuantityUpdateDTO();
        dto.setQuantity(2);
        UUID id = UUID.randomUUID();
        when(cartRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> cartService.updateQuantityById(id, dto));
    }

    @Test
    void deleteItemById_Found_Deletes() {
        UUID id = UUID.randomUUID();
        Cart cart = new Cart();
        when(cartRepository.findById(id)).thenReturn(Optional.of(cart));

        cartService.deleteItemById(id);

        verify(cartRepository).deleteById(id);
    }

    @Test
    void deleteItemById_NotFound_ThrowsEntityNotFound() {
        UUID id = UUID.randomUUID();
        when(cartRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> cartService.deleteItemById(id));
    }

    @Test
    void deleteAllItemsByUserId_CallsRepository() {
        UUID userId = UUID.randomUUID();
        cartService.deleteAllItemsByUserId(userId);
        verify(cartRepository).deleteAllByUserId(userId);
    }
}
