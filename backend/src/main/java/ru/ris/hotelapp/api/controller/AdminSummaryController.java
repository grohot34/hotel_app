package ru.ris.hotelapp.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.AdminSummaryDto;
import ru.ris.hotelapp.application.service.AdminConsoleService;

@RestController
@RequestMapping("/api/v1/admin/summary")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSummaryController {

    private final AdminConsoleService adminConsoleService;

    public AdminSummaryController(AdminConsoleService adminConsoleService) {
        this.adminConsoleService = adminConsoleService;
    }

    @GetMapping
    public ResponseEntity<AdminSummaryDto> summary() {
        return ResponseEntity.ok(adminConsoleService.summary());
    }
}
