package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.ChangePasswordRequest;
import ru.ris.hotelapp.api.dto.UpdateUserProfileRequest;
import ru.ris.hotelapp.api.dto.UserDto;
import ru.ris.hotelapp.application.service.AuthService;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.application.service.UserProfileService;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.security.EmailNormalization;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserRepository userRepository;
    private final UserProfileService userProfileService;
    private final AuthService authService;

    public UserController(
            UserRepository userRepository,
            UserProfileService userProfileService,
            AuthService authService) {
        this.userRepository = userRepository;
        this.userProfileService = userProfileService;
        this.authService = authService;
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<UserDto> getUserByEmail(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable String email) {
        String key = EmailNormalization.normalize(email);
        String selfKey = EmailNormalization.normalize(principal.getUsername());
        if (!key.equals(selfKey)) {
            throw BusinessRuleException.accessForbidden();
        }
        UserEntity user = userRepository.findByEmailIgnoreCase(key)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(email));

        return ResponseEntity.ok(new UserDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getCreatedAt().toString()
        ));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserDto> updateMe(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(userProfileService.updateProfile(principal.getUsername(), request));
    }

    @PostMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(principal.getUsername(), request);
        return ResponseEntity.noContent().build();
    }
}
