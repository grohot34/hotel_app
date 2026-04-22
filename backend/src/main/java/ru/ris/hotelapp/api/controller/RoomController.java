package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.RoomDto;
import ru.ris.hotelapp.api.dto.RoomSettingsDto;
import ru.ris.hotelapp.api.dto.UpdateRoomSettingsRequest;
import ru.ris.hotelapp.api.mapper.RoomMapper;
import ru.ris.hotelapp.application.service.GuestProfileService;
import ru.ris.hotelapp.application.service.RoomSettingsService;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomRepository;
import ru.ris.hotelapp.security.HotelUserPrincipal;

@RestController
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomSettingsService roomSettingsService;
    private final RoomMapper roomMapper;
    private final RoomRepository roomRepository;
    private final GuestProfileService guestProfileService;

    public RoomController(
            RoomSettingsService roomSettingsService,
            RoomMapper roomMapper,
            RoomRepository roomRepository,
            GuestProfileService guestProfileService) {
        this.roomSettingsService = roomSettingsService;
        this.roomMapper = roomMapper;
        this.roomRepository = roomRepository;
        this.guestProfileService = guestProfileService;
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<RoomDto> getRoom(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long roomId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        guestProfileService.assertGuestRoomForUser(user.getId(), roomId);
        var room = roomRepository.findById(roomId)
                .orElseThrow(() -> EntityNotFoundException.room(roomId));
        return ResponseEntity.ok(roomMapper.toRoomDto(room));
    }

    @GetMapping("/{roomId}/settings")
    public ResponseEntity<RoomSettingsDto> getSettings(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long roomId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        guestProfileService.assertGuestRoomForUser(user.getId(), roomId);
        return ResponseEntity.ok(roomSettingsService.getSettingsDtoForRoom(roomId));
    }

    @PatchMapping("/{roomId}/settings")
    public ResponseEntity<RoomSettingsDto> updateSettings(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long roomId,
            @Valid @RequestBody UpdateRoomSettingsRequest request) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        guestProfileService.assertGuestRoomForUser(user.getId(), roomId);
        var updated = roomSettingsService.updateSettings(roomId, request);
        return ResponseEntity.ok(roomMapper.toDto(updated));
    }
}
