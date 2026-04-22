package ru.ris.hotelapp.application.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.GuestDto;
import ru.ris.hotelapp.api.dto.UpdateGuestProfileRequest;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.support.reflection.RecordPayloadInspector;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.UserEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.UserRepository;
import ru.ris.hotelapp.security.EmailNormalization;

@Service
public class GuestProfileService {

    private static final Logger log = LoggerFactory.getLogger(GuestProfileService.class);

    private final GuestRepository guestRepository;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;

    public GuestProfileService(
            GuestRepository guestRepository,
            UserRepository userRepository,
            RoomRepository roomRepository) {
        this.guestRepository = guestRepository;
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
    }

    /**
     * Возвращает профиль гостя; если пользователь с ролью GUEST ещё без строки в {@code guests}
     * (старые регистрации), создаёт запись.
     */
    @Transactional
    public GuestDto getOrCreateGuestForUser(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> EntityNotFoundException.user(userId));

        GuestEntity guest = guestRepository.findByUser(user)
                .orElseGet(() -> {
                    if (!hasGuestRole(user)) {
                        throw BusinessRuleException.guestNotRegisteredForUser(userId);
                    }
                    return guestRepository.save(GuestEntity.builder()
                            .user(user)
                            .preferredLocale("be")
                            .build());
                });

        return toDto(guest);
    }

    @Transactional
    public GuestDto updateGuestForEmail(String email, UpdateGuestProfileRequest request) {
        String key = EmailNormalization.normalize(email);
        UserEntity user = userRepository.findByEmailIgnoreCase(key)
                .orElseThrow(() -> EntityNotFoundException.userByEmail(email));

        GuestEntity guest = guestRepository.findByUser(user)
                .orElseGet(() -> {
                    if (!hasGuestRole(user)) {
                        throw BusinessRuleException.guestProfileNotApplicable(user.getId());
                    }
                    return guestRepository.save(GuestEntity.builder()
                            .user(user)
                            .preferredLocale("be")
                            .build());
                });

        if (log.isDebugEnabled()) {
            log.debug(
                    "updateGuest profile patch (non-empty record components): {}",
                    RecordPayloadInspector.nonTrivialComponentNames(request));
        }

        guest.setPhone(blankToNull(request.phone()));
        guest.setPreferredLocale(blankToNull(request.preferredLocale()));
        guest.setNotes(blankToNull(request.notes()));

        if (request.roomNumber() != null) {
            String rn = blankToNull(request.roomNumber());
            if (rn == null) {
                guest.setRoom(null);
            } else {
                RoomEntity room = roomRepository.findByNumber(rn)
                        .orElseThrow(() -> EntityNotFoundException.roomNumber(rn));
                guest.setRoom(room);
            }
        }

        guestRepository.save(guest);
        return toDto(guest);
    }

    @Transactional(readOnly = true)
    public boolean userHasGuestRole(long userId) {
        return userRepository.findById(userId).map(GuestProfileService::hasGuestRole).orElse(false);
    }

    /**
     * Гость может читать/менять настройки только своей закреплённой комнаты.
     * Для пользователей без роли GUEST (админ, персонал) проверка не применяется.
     */
    @Transactional(readOnly = true)
    public void assertGuestRoomForUser(long userId, long roomId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> EntityNotFoundException.user(userId));
        if (!hasGuestRole(user)) {
            return;
        }
        GuestEntity guest = guestRepository.findByUser(user)
                .orElseThrow(EntityNotFoundException::guestProfileForUser);
        if (guest.getRoom() == null || !guest.getRoom().getId().equals(roomId)) {
            throw BusinessRuleException.accessForbidden();
        }
    }

    private static boolean hasGuestRole(UserEntity user) {
        return user.getRoles().stream().anyMatch(r -> "GUEST".equals(r.getName()));
    }

    private GuestDto toDto(GuestEntity guest) {
        RoomEntity room = guest.getRoom();
        return new GuestDto(
                guest.getId(),
                guest.getUser().getId(),
                guest.getPhone(),
                guest.getPreferredLocale(),
                guest.getNotes(),
                room != null ? room.getId() : null,
                room != null ? room.getNumber() : null
        );
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
