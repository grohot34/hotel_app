package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.ris.hotelapp.domain.model.OrderStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {

    List<OrderEntity> findByGuestOrderByCreatedAtDesc(GuestEntity guest);

    List<OrderEntity> findByRoomAndStatus(RoomEntity room, OrderStatus status);

    long countByStatusIn(Collection<OrderStatus> statuses);

    @Query(
            """
            SELECT DISTINCT o FROM OrderEntity o
            LEFT JOIN FETCH o.items i
            LEFT JOIN FETCH i.service
            LEFT JOIN FETCH o.guest g
            LEFT JOIN FETCH g.user
            LEFT JOIN FETCH o.room
            WHERE o.id = :id
            """)
    Optional<OrderEntity> findOneForAdminById(@Param("id") Long id);

    @Query(
            """
            SELECT o FROM OrderEntity o
            JOIN FETCH o.guest g
            JOIN FETCH g.user
            JOIN FETCH o.room
            WHERE o.id = :id
            """)
    Optional<OrderEntity> findByIdWithGuestUserAndRoom(@Param("id") Long id);
}

