package ru.ris.hotelapp.application.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.CreateSupportRequestRequest;
import ru.ris.hotelapp.api.dto.GuestDto;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.api.dto.SupportRequestAdminDto;
import ru.ris.hotelapp.api.dto.SupportRequestDto;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.domain.model.SupportRequestStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.SupportRequestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.SupportRequestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.spec.AdminListSpecifications;
import ru.ris.hotelapp.support.paging.AdminPageables;

import java.util.List;
import java.util.Set;

@Service
public class SupportRequestService {

    private static final Set<String> SUPPORT_SORT_FIELDS = Set.of(
            "id",
            "createdAt",
            "status",
            "subject",
            "guest.user.email",
            "room.number");

    private final GuestProfileService guestProfileService;
    private final GuestRepository guestRepository;
    private final SupportRequestRepository supportRequestRepository;

    public SupportRequestService(
            GuestProfileService guestProfileService,
            GuestRepository guestRepository,
            SupportRequestRepository supportRequestRepository) {
        this.guestProfileService = guestProfileService;
        this.guestRepository = guestRepository;
        this.supportRequestRepository = supportRequestRepository;
    }

    @Transactional
    public SupportRequestDto createForUser(Long userId, CreateSupportRequestRequest request) {
        if (!guestProfileService.userHasGuestRole(userId)) {
            throw BusinessRuleException.guestProfileNotApplicable(userId);
        }
        GuestDto profile = guestProfileService.getOrCreateGuestForUser(userId);
        GuestEntity guest = guestRepository.findById(profile.id())
                .orElseThrow(() -> EntityNotFoundException.guest(profile.id()));

        String subject = request.category().buildSubject();
        String details = request.details() != null ? request.details().trim() : "";
        String message = details.isEmpty()
                ? "Гость не оставил комментария — смотрите тему обращения."
                : details;

        RoomEntity room = guest.getRoom();
        SupportRequestEntity entity = SupportRequestEntity.builder()
                .guest(guest)
                .room(room)
                .subject(subject)
                .message(message)
                .status(SupportRequestStatus.OPEN)
                .build();
        SupportRequestEntity saved = supportRequestRepository.save(entity);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<SupportRequestDto> listForUser(Long userId) {
        if (!guestProfileService.userHasGuestRole(userId)) {
            return List.of();
        }
        GuestDto profile = guestProfileService.getOrCreateGuestForUser(userId);
        GuestEntity guest = guestRepository.findById(profile.id())
                .orElseThrow(() -> EntityNotFoundException.guest(profile.id()));
        return supportRequestRepository.findByGuestOrderByCreatedAtDesc(guest).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PagedResponse<SupportRequestAdminDto> listAllForAdmin(
            int page, int size, String sort, String direction, String q) {
        var pageable = AdminPageables.build(
                page, size, sort, direction, "createdAt", Sort.Direction.DESC, SUPPORT_SORT_FIELDS);
        Specification<SupportRequestEntity> spec = AdminListSpecifications.supportSearch(q);
        return PagedResponse.from(supportRequestRepository.findAll(spec, pageable).map(this::toAdminDto));
    }

    @Transactional
    public SupportRequestAdminDto updateStatusForAdmin(Long id, SupportRequestStatus status) {
        SupportRequestEntity e = supportRequestRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.supportRequest(id));
        e.setStatus(status);
        SupportRequestEntity saved = supportRequestRepository.save(e);
        return toAdminDto(saved);
    }

    private SupportRequestAdminDto toAdminDto(SupportRequestEntity e) {
        GuestEntity guest = e.getGuest();
        RoomEntity room = e.getRoom();
        String email = guest != null && guest.getUser() != null ? guest.getUser().getEmail() : null;
        Long guestId = guest != null ? guest.getId() : null;
        return new SupportRequestAdminDto(
                e.getId(),
                guestId,
                email,
                room != null ? room.getNumber() : null,
                e.getSubject(),
                e.getMessage(),
                e.getStatus(),
                e.getCreatedAt()
        );
    }

    private SupportRequestDto toDto(SupportRequestEntity e) {
        RoomEntity room = e.getRoom();
        return new SupportRequestDto(
                e.getId(),
                e.getSubject(),
                e.getMessage(),
                e.getStatus(),
                room != null ? room.getNumber() : null,
                e.getCreatedAt()
        );
    }
}
