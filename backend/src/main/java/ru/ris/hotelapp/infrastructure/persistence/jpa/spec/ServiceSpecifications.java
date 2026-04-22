package ru.ris.hotelapp.infrastructure.persistence.jpa.spec;

import org.springframework.data.jpa.domain.Specification;
import ru.ris.hotelapp.domain.model.ServiceCategory;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;

public final class ServiceSpecifications {

    private ServiceSpecifications() {
    }

    public static Specification<ServiceEntity> active() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    public static Specification<ServiceEntity> categoryEquals(ServiceCategory category) {
        if (category == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("category"), category);
    }

    public static Specification<ServiceEntity> search(String q) {
        if (q == null || q.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + q.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern),
                cb.like(cb.lower(cb.coalesce(root.get("longDescription"), "")), pattern),
                cb.like(cb.lower(root.get("code")), pattern)
        );
    }
}
