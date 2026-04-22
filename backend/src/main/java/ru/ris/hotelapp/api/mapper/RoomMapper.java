package ru.ris.hotelapp.api.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import ru.ris.hotelapp.api.dto.RoomDto;
import ru.ris.hotelapp.api.dto.RoomSettingsDto;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomSettingsEntity;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoomMapper {

    @Mapping(target = "status", source = "status")
    RoomDto toDto(RoomEntity entity);
    
    default RoomDto toRoomDto(RoomEntity entity) {
        return toDto(entity);
    }

    @Mapping(target = "roomId", source = "room.id")
    RoomSettingsDto toDto(RoomSettingsEntity entity);
}

