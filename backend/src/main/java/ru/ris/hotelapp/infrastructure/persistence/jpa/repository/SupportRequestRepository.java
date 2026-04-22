package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.ris.hotelapp.domain.model.SupportRequestStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.SupportRequestEntity;

import java.util.List;

public interface SupportRequestRepository extends JpaRepository<SupportRequestEntity, Long>,
        JpaSpecificationExecutor<SupportRequestEntity> {

    List<SupportRequestEntity> findByRoomAndStatus(RoomEntity room, SupportRequestStatus status);

    List<SupportRequestEntity> findByGuestOrderByCreatedAtDesc(GuestEntity guest);

    long countByStatus(SupportRequestStatus status);

}

