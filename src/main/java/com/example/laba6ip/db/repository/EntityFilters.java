package com.example.laba6ip.db.repository;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

public final class EntityFilters {
    private EntityFilters() {
    }

    public static <T> Specification<T> matching(
            String search,
            String nameField,
            Enum<?> status, Enum<?> priority,
            UUID projectId,
            UUID teamId
    ) {
        return (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();

            if (search != null && !search.isBlank()) {
                var escaped = search.trim().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");

                var pattern = "%" + escaped + "%";

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get(nameField)), pattern, '\\'),
                        cb.like(cb.lower(root.get("description")), pattern, '\\')));
            }

            if (status != null) predicates.add(cb.equal(root.get("status"), status));

            if (priority != null) predicates.add(cb.equal(root.get("priority"), priority));

            if (projectId != null) predicates.add(cb.equal(root.get("project").get("id"), projectId));

            if (teamId != null) predicates.add(cb.equal(root.get("team").get("id"), teamId));

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
