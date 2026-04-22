package ru.ris.hotelapp.api.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.ris.hotelapp.api.dto.ServiceDto;
import ru.ris.hotelapp.api.dto.ServicePageResponse;
import ru.ris.hotelapp.application.service.ServiceCatalogService;
import ru.ris.hotelapp.domain.model.ServiceCategory;

@RestController
@RequestMapping("/api/v1/services")
@Validated
public class ServiceController {

    private final ServiceCatalogService serviceCatalogService;

    public ServiceController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping
    public ResponseEntity<ServicePageResponse> getServices(
            @RequestParam(value = "category", required = false) ServiceCategory category,
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "sort", defaultValue = "name_asc") String sort,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(value = "size", defaultValue = "10") @Min(1) @Max(ServiceCatalogService.MAX_PAGE_SIZE) int size) {
        return ResponseEntity.ok(serviceCatalogService.getActiveServicesPage(category, q, sort, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceDto> getService(@PathVariable Long id) {
        return ResponseEntity.ok(serviceCatalogService.getActiveServiceById(id));
    }
}
