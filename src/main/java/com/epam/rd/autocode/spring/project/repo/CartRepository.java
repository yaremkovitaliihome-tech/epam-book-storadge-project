package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {

    List<Cart> findAllByUserId(UUID userId);

    boolean existsByUserIdAndBookId(UUID userId, UUID bookId);

    void deleteAllByUserId(UUID userId);
}
