package ru.ris.hotelapp.application.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.UpdateUserProfileRequest;
import ru.ris.hotelapp.api.dto.UserDto;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.security.EmailNormalization;

@Service
public class UserProfileService {

    private final UserRepository userRepository;

    public UserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public UserDto updateProfile(String email, UpdateUserProfileRequest request) {
        String key = EmailNormalization.normalize(email);
        UserEntity user = userRepository.findByEmailIgnoreCase(key)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(email));
        if (request.fullName() != null) {
            user.setFullName(request.fullName().isBlank() ? null : request.fullName().trim());
        }
        userRepository.save(user);
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getCreatedAt().toString()
        );
    }
}
