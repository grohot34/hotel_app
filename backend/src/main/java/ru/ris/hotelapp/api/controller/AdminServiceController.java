package ru.ris.hotelapp.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.api.dto.ServiceAdminDto;
import ru.ris.hotelapp.api.dto.UpsertServiceRequest;
import ru.ris.hotelapp.application.service.ServiceManagementService;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/admin/services")
@PreAuthorize("hasRole('ADMIN')")
public class AdminServiceController {

    private final ServiceManagementService serviceManagementService;

    public AdminServiceController(ServiceManagementService serviceManagementService) {
        this.serviceManagementService = serviceManagementService;
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ServiceAdminDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String q) {
        return ResponseEntity.ok(serviceManagementService.findAllPaged(page, size, sort, direction, q));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceAdminDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(serviceManagementService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ServiceAdminDto> create(@Valid @RequestBody UpsertServiceRequest request) {
        var created = serviceManagementService.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .location(URI.create("/api/v1/admin/services/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServiceAdminDto> update(@PathVariable Long id,
                                                  @Valid @RequestBody UpsertServiceRequest request) {
        return ResponseEntity.ok(serviceManagementService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        serviceManagementService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
