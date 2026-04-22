package ru.ris.hotelapp.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.ris.hotelapp.api.dto.OrderDto;
import ru.ris.hotelapp.api.dto.OrderItemDto;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.OrderItemEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    @Mapping(target = "guestId", source = "guest.id")
    @Mapping(target = "roomId", source = "room.id")
    OrderDto toDto(OrderEntity entity);

    @Mapping(target = "serviceId", source = "service.id")
    @Mapping(target = "serviceName", source = "service.name")
    OrderItemDto toDto(OrderItemEntity entity);
}

