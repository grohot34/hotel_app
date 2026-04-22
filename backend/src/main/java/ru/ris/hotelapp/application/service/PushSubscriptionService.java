package ru.ris.hotelapp.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.PushSubscribeRequest;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.PushSubscriptionEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.PushSubscriptionRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.security.HotelUserPrincipal;

import java.util.Optional;

@Service
public class PushSubscriptionService {

    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final UserRepository userRepository;

    public PushSubscriptionService(
            PushSubscriptionRepository pushSubscriptionRepository,
            UserRepository userRepository) {
        this.pushSubscriptionRepository = pushSubscriptionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void subscribe(HotelUserPrincipal principal, PushSubscribeRequest request) {
        UserEntity user = userRepository.findById(principal.getId())
                .orElseThrow(() -> EntityNotFoundException.user(principal.getId()));
        Optional<PushSubscriptionEntity> existing = pushSubscriptionRepository.findByEndpoint(request.getEndpoint());
        if (existing.isPresent()) {
            PushSubscriptionEntity entity = existing.get();
            entity.setUser(user);
            entity.setP256dhKey(request.getKeys().getP256dh());
            entity.setAuthSecret(request.getKeys().getAuth());
            return;
        }
        pushSubscriptionRepository.save(PushSubscriptionEntity.builder()
                .user(user)
                .endpoint(request.getEndpoint())
                .p256dhKey(request.getKeys().getP256dh())
                .authSecret(request.getKeys().getAuth())
                .build());
    }

    @Transactional
    public void unsubscribe(HotelUserPrincipal principal, String endpoint) {
        UserEntity user = userRepository.findById(principal.getId())
                .orElseThrow(() -> EntityNotFoundException.user(principal.getId()));
        pushSubscriptionRepository.deleteByUserAndEndpoint(user, endpoint);
    }
}
