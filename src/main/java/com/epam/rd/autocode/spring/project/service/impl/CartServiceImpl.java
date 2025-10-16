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
import com.epam.rd.autocode.spring.project.service.CartService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    private final UserRepository userRepository;

    private final BookRepository bookRepository;

    private final ModelMapper modelMapper;

    private final CartMapper cartMapper;

    @Override
    public List<CartResponseDTO> getAllCartItemsByUserId(UUID id) {
        return cartRepository.findAllByUserId(id)
                .stream()
                .map(cartMapper::toDto) // використовуємо кастомний мапер
                .toList();
    }

    @Override
    public CartResponseDTO createItem(UUID userId, CartRequestDTO dto) {
        if (cartRepository.existsByUserIdAndBookId(userId, dto.getBookId())) {
            throw new EntityAlreadyExistsException("This item already exists");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));
        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + dto.getBookId()));

        Cart cart = cartMapper.toEntity(dto, user, book);
        Cart saved = cartRepository.save(cart);
        return cartMapper.toDto(saved);
    }


    @Override
    public CartResponseDTO updateQuantityById(UUID id, QuantityUpdateDTO quantity) {
        if (quantity.getQuantity() < 1) {
            throw new InvalidRequestException("Quantity cannot be less than 1");
        }
        Cart cart = cartRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Cart item not found with id: " + id));
        cart.setQuantity(quantity.getQuantity());
        var updated = cartRepository.save(cart);
        return cartMapper.toDto(updated);
    }

    @Override
    public void deleteItemById(UUID id) {
        cartRepository.findById(id).ifPresentOrElse(
                cart -> cartRepository.deleteById(id),
                () -> {
                    throw new EntityNotFoundException("Cart item not found with id: " + id);
                });
    }

    @Override
    @Transactional
    public void deleteAllItemsByUserId(UUID id) {
        cartRepository.deleteAllByUserId(id);
    }
}
