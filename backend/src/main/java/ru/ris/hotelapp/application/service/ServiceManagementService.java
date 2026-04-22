package ru.ris.hotelapp.application.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.PagedResponse;
import ru.ris.hotelapp.api.dto.ServiceAdminDto;
import ru.ris.hotelapp.api.dto.UpsertServiceRequest;
import ru.ris.hotelapp.api.mapper.ServiceMapper;
import ru.ris.hotelapp.config.CacheNames;
import ru.ris.hotelapp.domain.exception.ConflictException;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.ServiceRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.spec.AdminListSpecifications;
import ru.ris.hotelapp.support.paging.AdminPageables;

import java.util.Set;

@Service
public class ServiceManagementService {

    private static final Set<String> SERVICE_SORT_FIELDS =
            Set.of("id", "code", "name", "category", "basePrice", "active");

    private final ServiceRepository serviceRepository;
    private final ServiceMapper serviceMapper;

    public ServiceManagementService(ServiceRepository serviceRepository, ServiceMapper serviceMapper) {
        this.serviceRepository = serviceRepository;
        this.serviceMapper = serviceMapper;
    }

    @Transactional(readOnly = true)
    public PagedResponse<ServiceAdminDto> findAllPaged(
            int page, int size, String sort, String direction, String q) {
        var pageable = AdminPageables.build(
                page, size, sort, direction, "code", Sort.Direction.ASC, SERVICE_SORT_FIELDS);
        Specification<ServiceEntity> spec = AdminListSpecifications.serviceSearch(q);
        return PagedResponse.from(serviceRepository.findAll(spec, pageable).map(serviceMapper::toAdminDto));
    }

    @Transactional(readOnly = true)
    public ServiceAdminDto getById(Long id) {
        ServiceEntity entity = serviceRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.service(id));
        return serviceMapper.toAdminDto(entity);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.SERVICE_CATALOG, allEntries = true)
    public ServiceAdminDto create(UpsertServiceRequest request) {
        String normalizedCode = request.code().trim();
        if (serviceRepository.findByCode(normalizedCode).isPresent()) {
            throw ConflictException.serviceCodeTaken(normalizedCode);
        }
        ServiceEntity entity = ServiceEntity.builder()
                .code(normalizedCode)
                .name(request.name().trim())
                .description(request.description() != null ? request.description().trim() : null)
                .longDescription(blankToNull(request.longDescription()))
                .category(request.category())
                .basePrice(request.basePrice())
                .active(request.active())
                .availableFrom(request.availableFrom())
                .availableTo(request.availableTo())
                .build();
        return serviceMapper.toAdminDto(serviceRepository.save(entity));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.SERVICE_CATALOG, allEntries = true)
    public ServiceAdminDto update(Long id, UpsertServiceRequest request) {
        ServiceEntity entity = serviceRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.service(id));
        String normalizedCode = request.code().trim();
        serviceRepository.findByCode(normalizedCode)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw ConflictException.serviceCodeTakenByOther(normalizedCode);
                });

        entity.setCode(normalizedCode);
        entity.setName(request.name().trim());
        entity.setDescription(request.description() != null ? request.description().trim() : null);
        entity.setCategory(request.category());
        entity.setBasePrice(request.basePrice());
        entity.setActive(request.active());
        entity.setAvailableFrom(request.availableFrom());
        entity.setAvailableTo(request.availableTo());
        return serviceMapper.toAdminDto(serviceRepository.save(entity));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.SERVICE_CATALOG, allEntries = true)
    public void deactivate(Long id) {
        ServiceEntity entity = serviceRepository.findById(id)
                .orElseThrow(() -> EntityNotFoundException.service(id));
        entity.setActive(false);
        serviceRepository.save(entity);
    }

    private static String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
