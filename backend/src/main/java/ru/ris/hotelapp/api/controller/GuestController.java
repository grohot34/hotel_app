package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.GuestDto;
import ru.ris.hotelapp.api.dto.UpdateGuestProfileRequest;
import ru.ris.hotelapp.application.service.GuestProfileService;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.security.HotelUserPrincipal;

@RestController
@RequestMapping("/api/v1/guests")
public class GuestController {

    private final GuestProfileService guestProfileService;

    public GuestController(GuestProfileService guestProfileService) {
        this.guestProfileService = guestProfileService;
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<GuestDto> getGuestByUser(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Long userId) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        if (!user.getId().equals(userId)) {
            throw BusinessRuleException.accessForbidden();
        }
        if (!guestProfileService.userHasGuestRole(userId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(guestProfileService.getOrCreateGuestForUser(userId));
    }

    @PatchMapping("/me")
    public ResponseEntity<GuestDto> updateMyGuest(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody UpdateGuestProfileRequest request) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        if (!guestProfileService.userHasGuestRole(user.getId())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(guestProfileService.updateGuestForEmail(principal.getUsername(), request));
    }
}
