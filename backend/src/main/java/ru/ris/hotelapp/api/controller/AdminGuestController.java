package ru.ris.hotelapp.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.AdminGuestDto;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.application.service.AdminConsoleService;

@RestController
@RequestMapping("/api/v1/admin/guests")
@PreAuthorize("hasRole('ADMIN')")
public class AdminGuestController {

    private final AdminConsoleService adminConsoleService;

    public AdminGuestController(AdminConsoleService adminConsoleService) {
        this.adminConsoleService = adminConsoleService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<AdminGuestDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(adminConsoleService.listGuests(page, size, sort, direction, q));
    }
}
