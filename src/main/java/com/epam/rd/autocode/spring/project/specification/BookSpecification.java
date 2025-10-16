package com.epam.rd.autocode.spring.project.specification;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

public class BookSpecification {

    public static Specification<Book> nameContains(String search) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("name")), "%" + search.toLowerCase() + "%");
    }

    public static Specification<Book> genreIn(List<String> genres) {
        return (root, query, cb) -> root.get("genre").in(genres);
    }

    public static Specification<Book> ageGroupIn(List<String> ageGroups) {
        return (root, query, cb) ->
                root.get("ageGroup").in(ageGroups.stream().map(AgeGroup::valueOf).toList());
    }

    public static Specification<Book> languageIn(List<String> languages) {
        return (root, query, cb) ->
                root.get("language").in(languages.stream().map(Language::valueOf).toList());
    }

    public static Specification<Book> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            if (min != null && max != null) {
                return cb.between(root.get("price"), min, max);
            } else if (min != null) {
                return cb.greaterThanOrEqualTo(root.get("price"), min);
            } else if (max != null) {
                return cb.lessThanOrEqualTo(root.get("price"), max);
            }
            return cb.conjunction();
        };
    }
}

