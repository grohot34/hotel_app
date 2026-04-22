package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.ris.hotelapp.domain.model.ServiceCategory;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;

import java.util.List;
import java.util.Optional;

public interface ServiceRepository extends JpaRepository<ServiceEntity, Long>, JpaSpecificationExecutor<ServiceEntity> {

    Optional<ServiceEntity> findByCode(String code);

    List<ServiceEntity> findByCategoryAndActiveIsTrue(ServiceCategory category);

    long countByActive(boolean active);
}

