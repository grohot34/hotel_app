package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.IntegrationTokenEntity;

import java.util.List;

public interface IntegrationTokenRepository extends JpaRepository<IntegrationTokenEntity, Long> {

    List<IntegrationTokenEntity> findByGuestAndProvider(GuestEntity guest, String provider);
}

