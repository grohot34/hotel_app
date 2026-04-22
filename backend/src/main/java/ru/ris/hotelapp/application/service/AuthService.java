package ru.ris.hotelapp.application.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.AuthRequest;
import ru.ris.hotelapp.api.dto.ChangePasswordRequest;
import ru.ris.hotelapp.api.dto.RegisterRequest;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoleEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoleRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomRepository;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.ConflictException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.security.EmailNormalization;
import ru.ris.hotelapp.security.JwtTokenProvider;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final GuestRepository guestRepository;
    private final RoleRepository roleRepository;
    private final RoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository,
                       GuestRepository guestRepository,
                       RoleRepository roleRepository,
                       RoomRepository roomRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.guestRepository = guestRepository;
        this.roleRepository = roleRepository;
        this.roomRepository = roomRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public UserEntity registerGuest(RegisterRequest request) {
        String email = EmailNormalization.normalize(request.email());
        if (email == null || email.isBlank()) {
            throw BusinessRuleException.emailRequired();
        }
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw ConflictException.userAlreadyExists(email);
        }

        RoleEntity guestRole = roleRepository.findByName("GUEST")
                .orElseGet(() -> roleRepository.save(RoleEntity.builder()
                        .name("GUEST")
                        .description("Hotel guest")
                        .build()));

        UserEntity user = UserEntity.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .build();
        user.getRoles().add(guestRole);

        UserEntity saved = userRepository.save(user);

        String roomNum = request.roomNumber().trim();
        RoomEntity room = roomRepository.findByNumber(roomNum)
                .orElseThrow(EntityNotFoundException::roomNumberAtRegistration);

        guestRepository.save(GuestEntity.builder()
                .user(saved)
                .preferredLocale("be")
                .room(room)
                .build());

        return saved;
    }

    public String login(AuthRequest request) {
        String email = EmailNormalization.normalize(request.email());
        if (email == null || email.isBlank()) {
            throw BusinessRuleException.emailRequired();
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password())
        );
        return jwtTokenProvider.generateToken(authentication);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        String key = EmailNormalization.normalize(email);
        UserEntity user = userRepository.findByEmailIgnoreCase(key)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(email));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw BusinessRuleException.invalidCurrentPassword();
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}

