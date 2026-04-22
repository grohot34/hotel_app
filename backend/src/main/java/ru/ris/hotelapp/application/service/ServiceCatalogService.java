package ru.ris.hotelapp.application.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.ServiceDto;
import ru.ris.hotelapp.api.dto.ServicePageResponse;
import ru.ris.hotelapp.api.mapper.ServiceMapper;
import ru.ris.hotelapp.domain.exception.BusinessRuleException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.domain.model.ServiceCategory;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.ServiceRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.spec.ServiceSpecifications;

@Service
@Transactional(readOnly = true)
public class ServiceCatalogService {

    public static final int MAX_PAGE_SIZE = 10;

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    public ServiceCatalogService(ServiceRepository serviceRepository, ServiceMapper serviceMapper) {
        this.serviceRepository = serviceRepository;
        this.serviceMapper = serviceMapper;
    }

    public ServicePageResponse getActiveServicesPage(
            ServiceCategory category,
            String q,
            String sortParam,
            int page,
            int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        Sort sort = resolveSort(sortParam);

        Specification<ServiceEntity> spec = Specification.where(ServiceSpecifications.active())
                .and(ServiceSpecifications.categoryEquals(category))
                .and(ServiceSpecifications.search(q));

        Page<ServiceEntity> result = serviceRepository.findAll(spec, PageRequest.of(safePage, safeSize, sort));

        return new ServicePageResponse(
                result.getContent().stream().map(serviceMapper::toDto).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    public ServiceDto getActiveServiceById(Long id) {
        ServiceEntity entity = serviceRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.serviceByCatalogId(id));
        if (!entity.isActive()) {
            throw BusinessRuleException.serviceInactiveInCatalog();
        }
        return serviceMapper.toDto(entity);
    }

    private static Sort resolveSort(String sortParam) {
        if (sortParam == null || sortParam.isBlank()) {
            return Sort.by("name").ascending();
        }
        return switch (sortParam.trim()) {
            case "name_desc" -> Sort.by("name").descending();
            case "price_asc" -> Sort.by("basePrice").ascending();
            case "price_desc" -> Sort.by("basePrice").descending();
            case "name_asc" -> Sort.by("name").ascending();
            default -> Sort.by("name").ascending();
        };
    }
}
