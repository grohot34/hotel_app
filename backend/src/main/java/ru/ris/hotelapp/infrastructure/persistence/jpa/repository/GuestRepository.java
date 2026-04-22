package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;

import java.util.Optional;

public interface GuestRepository extends JpaRepository<GuestEntity, Long>, JpaSpecificationExecutor<GuestEntity> {

    Optional<GuestEntity> findByUser(UserEntity user);
}

