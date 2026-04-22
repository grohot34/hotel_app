package ru.ris.hotelapp.application.service.oauth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoleEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoleRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;

import java.util.UUID;

/**
 * Создание пользователя и гостя по данным Google. Отдельная транзакция REQUIRES_NEW,
 * плюс повторный вызов из {@link ru.ris.hotelapp.security.OAuth2LoginSuccessHandler}
 * сразу перед выдачей JWT — устраняет гонку, когда UserDetailsService не видит только что созданную строку.
 */
@Service
public class GoogleOAuthUserProvisioningService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final GuestRepository guestRepository;
    private final PasswordEncoder passwordEncoder;

    public GoogleOAuthUserProvisioningService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            GuestRepository guestRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.guestRepository = guestRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ensureUserAndGuest(String email, String fullName) {
        var existingOpt = userRepository.findByEmailIgnoreCase(email);
        if (existingOpt.isPresent()) {
            UserEntity existing = existingOpt.get();
            if (guestRepository.findByUser(existing).isEmpty()) {
                guestRepository.save(GuestEntity.builder()
                        .user(existing)
                        .preferredLocale("be")
                        .build());
            }
            return;
        }

        RoleEntity guestRole = roleRepository.findByName("GUEST")
                .orElseGet(() -> roleRepository.save(RoleEntity.builder()
                        .name("GUEST")
                        .description("Hotel guest")
                        .build()));

        UserEntity user = UserEntity.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(UUID.randomUUID().toString()))
                .fullName(fullName)
                .build();
        user.getRoles().add(guestRole);
        userRepository.saveAndFlush(user);

        GuestEntity guest = GuestEntity.builder()
                .user(user)
                .preferredLocale("be")
                .build();
        guestRepository.save(guest);
    }
}
