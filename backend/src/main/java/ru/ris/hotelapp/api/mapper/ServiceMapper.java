package ru.ris.hotelapp.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.ris.hotelapp.api.dto.ServiceAdminDto;
import ru.ris.hotelapp.api.dto.ServiceDto;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.ServiceEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ServiceMapper {

    ServiceDto toDto(ServiceEntity entity);

    ServiceAdminDto toAdminDto(ServiceEntity entity);
}

