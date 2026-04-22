package ru.ris.hotelapp.infrastructure.persistence.jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.PushSubscriptionEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface PushSubscriptionRepository extends JpaRepository<PushSubscriptionEntity, Long> {

    List<PushSubscriptionEntity> findByUser_Id(Long userId);

    Optional<PushSubscriptionEntity> findByEndpoint(String endpoint);

    void deleteByUserAndEndpoint(UserEntity user, String endpoint);
}
