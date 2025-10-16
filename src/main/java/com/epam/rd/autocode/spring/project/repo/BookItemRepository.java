package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.BookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookItemRepository extends JpaRepository<BookItem, UUID> {

    List<BookItem> findAllByOrderId(UUID orderId);

    boolean existsByOrderIdAndBookId(UUID orderId, UUID bookId);

    void deleteAllByOrderId(UUID orderId);
}
