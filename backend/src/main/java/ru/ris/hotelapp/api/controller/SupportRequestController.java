package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.CreateSupportRequestRequest;
import ru.ris.hotelapp.api.dto.SupportRequestDto;
import ru.ris.hotelapp.application.service.SupportRequestService;
import ru.ris.hotelapp.security.HotelUserPrincipal;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/support-requests")
public class SupportRequestController {

    private final SupportRequestService supportRequestService;

    public SupportRequestController(SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    @PostMapping
    public ResponseEntity<SupportRequestDto> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody CreateSupportRequestRequest request) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        SupportRequestDto dto = supportRequestService.createForUser(user.getId(), request);
        return ResponseEntity.created(URI.create("/api/v1/support-requests/" + dto.id())).body(dto);
    }

    @GetMapping("/me")
    public ResponseEntity<List<SupportRequestDto>> myRequests(@AuthenticationPrincipal UserDetails principal) {
        if (!(principal instanceof HotelUserPrincipal user)) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(supportRequestService.listForUser(user.getId()));
    }
}
