package ru.ris.hotelapp.infrastructure.persistence.jpa.spec;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.SupportRequestEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AdminListSpecifications {

    private AdminListSpecifications() {
    }

    public static Specification<RoomEntity> roomSearch(String q) {
        if (q == null || q.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String p = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("number")), p),
                cb.like(cb.lower(cb.coalesce(root.get("description"), cb.literal(""))), p),
                cb.like(cb.lower(root.get("type").as(String.class)), p),
                cb.like(cb.lower(root.get("status").as(String.class)), p)
        );
    }

    public static Specification<GuestEntity> guestSearch(String q) {
        if (q == null || q.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String p = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> {
            var user = root.join("user", JoinType.INNER);
            var room = root.join("room", JoinType.LEFT);
            return cb.or(
                    cb.like(cb.lower(user.get("email")), p),
                    cb.like(cb.lower(cb.coalesce(user.get("fullName"), cb.literal(""))), p),
                    cb.like(cb.lower(cb.coalesce(root.get("phone"), cb.literal(""))), p),
                    cb.like(cb.lower(cb.coalesce(room.get("number"), cb.literal(""))), p),
                    cb.like(cb.lower(cb.coalesce(root.get("preferredLocale"), cb.literal(""))), p)
            );
        };
    }

    public static Specification<OrderEntity> orderSearch(String q) {
        return (root, query, cb) -> {
            query.distinct(true);
            if (q == null || q.isBlank()) {
                return cb.conjunction();
            }
            String t = q.trim();
            String p = "%" + t.toLowerCase(Locale.ROOT) + "%";
            var guest = root.join("guest", JoinType.INNER);
            var user = guest.join("user", JoinType.INNER);
            var room = root.join("room", JoinType.INNER);
            List<Predicate> parts = new ArrayList<>();
            parts.add(cb.like(cb.lower(user.get("email")), p));
            parts.add(cb.like(cb.lower(room.get("number")), p));
            parts.add(cb.like(cb.lower(root.get("status").as(String.class)), p));
            if (t.chars().allMatch(Character::isDigit)) {
                try {
                    parts.add(cb.equal(root.get("id"), Long.parseLong(t)));
                } catch (NumberFormatException ignored) {
                    // ignore
                }
            }
            return cb.or(parts.toArray(Predicate[]::new));
        };
    }

    public static Specification<SupportRequestEntity> supportSearch(String q) {
        return (root, query, cb) -> {
            query.distinct(true);
            if (q == null || q.isBlank()) {
                return cb.conjunction();
            }
            String p = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
            var room = root.join("room", JoinType.LEFT);
            var guest = root.join("guest", JoinType.LEFT);
            var user = guest.join("user", JoinType.LEFT);
            return cb.or(
                    cb.like(cb.lower(root.get("subject")), p),
                    cb.like(cb.lower(root.get("message")), p),
                    cb.like(cb.lower(cb.coalesce(room.get("number"), cb.literal(""))), p),
                    cb.like(cb.lower(cb.coalesce(user.get("email"), cb.literal(""))), p),
                    cb.like(cb.lower(root.get("status").as(String.class)), p)
            );
        };
    }

    public static Specification<ServiceEntity> serviceSearch(String q) {
        if (q == null || q.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String p = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("code")), p),
                cb.like(cb.lower(root.get("name")), p),
                cb.like(cb.lower(cb.coalesce(root.get("description"), cb.literal(""))), p),
                cb.like(cb.lower(cb.coalesce(root.get("longDescription"), cb.literal(""))), p),
                cb.like(cb.lower(root.get("category").as(String.class)), p)
        );
    }
}
