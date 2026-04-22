package ru.ris.hotelapp.application.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.AdminGuestDto;
import ru.ris.hotelapp.api.dto.AdminRoomDto;
import ru.ris.hotelapp.api.dto.AdminSummaryDto;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.domain.model.SupportRequestStatus;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.GuestEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.GuestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.ServiceRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.SupportRequestRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.spec.AdminListSpecifications;
import ru.ris.hotelapp.support.paging.AdminPageables;

import java.util.Set;

@Service
public class AdminConsoleService {

    private static final Set<String> ROOM_SORT_FIELDS =
            Set.of("id", "number", "floor", "type", "status", "basePrice");
    private static final Set<String> GUEST_SORT_FIELDS = Set.of(
            "id",
            "phone",
            "preferredLocale",
            "user.email",
            "user.fullName",
            "room.number");

    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final ServiceRepository serviceRepository;
    private final SupportRequestRepository supportRequestRepository;
    private final AdminOrderService adminOrderService;

    public AdminConsoleService(
            RoomRepository roomRepository,
            GuestRepository guestRepository,
            ServiceRepository serviceRepository,
            SupportRequestRepository supportRequestRepository,
            AdminOrderService adminOrderService) {
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.serviceRepository = serviceRepository;
        this.supportRequestRepository = supportRequestRepository;
        this.adminOrderService = adminOrderService;
    }

    @Transactional(readOnly = true)
    public AdminSummaryDto summary() {
        return new AdminSummaryDto(
                roomRepository.count(),
                guestRepository.count(),
                serviceRepository.countByActive(true),
                serviceRepository.count(),
                supportRequestRepository.countByStatus(SupportRequestStatus.OPEN),
                adminOrderService.countPipelineOrders(),
                adminOrderService.countTotalOrders()
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminGuestDto> listGuests(
            int page, int size, String sort, String direction, String q) {
        var pageable = AdminPageables.build(
                page, size, sort, direction, "id", Sort.Direction.DESC, GUEST_SORT_FIELDS);
        Specification<GuestEntity> spec = AdminListSpecifications.guestSearch(q);
        return PagedResponse.from(guestRepository.findAll(spec, pageable).map(this::toGuestDto));
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdminRoomDto> listRooms(
            int page, int size, String sort, String direction, String q) {
        var pageable = AdminPageables.build(
                page, size, sort, direction, "floor", Sort.Direction.ASC, ROOM_SORT_FIELDS);
        Specification<RoomEntity> spec = AdminListSpecifications.roomSearch(q);
        return PagedResponse.from(roomRepository.findAll(spec, pageable).map(this::toRoomDto));
    }

    private AdminGuestDto toGuestDto(GuestEntity g) {
        var room = g.getRoom();
        return new AdminGuestDto(
                g.getId(),
                g.getUser().getId(),
                g.getUser().getEmail(),
                g.getUser().getFullName(),
                g.getPhone(),
                room != null ? room.getNumber() : null,
                g.getPreferredLocale()
        );
    }

    private AdminRoomDto toRoomDto(RoomEntity r) {
        return new AdminRoomDto(
                r.getId(),
                r.getNumber(),
                r.getFloor(),
                r.getType(),
                r.getStatus().name(),
                r.getBasePrice(),
                r.getDescription()
        );
    }
}
