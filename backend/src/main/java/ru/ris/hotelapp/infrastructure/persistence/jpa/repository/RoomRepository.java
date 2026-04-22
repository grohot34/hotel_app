package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.ris.hotelapp.domain.model.RoomStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<RoomEntity, Long>, JpaSpecificationExecutor<RoomEntity> {

    Optional<RoomEntity> findByNumber(String number);

    List<RoomEntity> findByStatus(RoomStatus status);
}

