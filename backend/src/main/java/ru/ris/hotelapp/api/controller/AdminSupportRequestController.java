package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.api.dto.SupportRequestAdminDto;
import ru.ris.hotelapp.api.dto.UpdateSupportRequestStatusRequest;
import ru.ris.hotelapp.application.service.SupportRequestService;

@RestController
@RequestMapping("/api/v1/admin/support-requests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSupportRequestController {

    private final SupportRequestService supportRequestService;

    public AdminSupportRequestController(SupportRequestService supportRequestService) {
        this.supportRequestService = supportRequestService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<SupportRequestAdminDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(supportRequestService.listAllForAdmin(page, size, sort, direction, q));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SupportRequestAdminDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSupportRequestStatusRequest request) {
        return ResponseEntity.ok(supportRequestService.updateStatusForAdmin(id, request.status()));
    }
}
