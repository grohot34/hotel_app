package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomSettingsEntity;

import java.util.Optional;

public interface RoomSettingsRepository extends JpaRepository<RoomSettingsEntity, Long> {

    Optional<RoomSettingsEntity> findByRoom(RoomEntity room);
}

