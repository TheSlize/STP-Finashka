package ru.circus.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

final class Specs {

    private Specs() {
    }

    static <T> Specification<T> contains(String field, String value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : like(cb, path(root, field), value);
    }

    static <T> Specification<T> equal(String field, Object value) {
        return (root, query, cb) -> value == null ? cb.conjunction() : cb.equal(path(root, field), value);
    }

    static <T, V extends Comparable<? super V>> Specification<T> from(String field, V value) {
        return (root, query, cb) -> value == null ? cb.conjunction()
                : cb.greaterThanOrEqualTo(root.get(field), value);
    }

    static <T, V extends Comparable<? super V>> Specification<T> to(String field, V value) {
        return (root, query, cb) -> value == null ? cb.conjunction()
                : cb.lessThanOrEqualTo(root.get(field), value);
    }

    static <T> Specification<T> itemContains(Class<T> type, String collection, String field, String value) {
        return (root, query, cb) -> {
            if (value == null) {
                return cb.conjunction();
            }
            Subquery<Long> ids = query.subquery(Long.class);
            Root<T> owner = ids.from(type);
            ids.select(owner.<Long>get("id"))
                    .where(like(cb, owner.join(collection).<String>get(field), value));
            return root.<Long>get("id").in(ids);
        };
    }

    private static <T, V> Path<V> path(Root<T> root, String field) {
        int dot = field.indexOf('.');
        if (dot < 0) {
            return root.get(field);
        }
        return root.get(field.substring(0, dot)).get(field.substring(dot + 1));
    }

    private static Predicate like(CriteriaBuilder cb, Expression<String> field, String value) {
        String pattern = value.toLowerCase()
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
        return cb.like(cb.lower(field), "%" + pattern + "%", '!');
    }
}
