package ru.ris.hotelapp.application.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.ris.hotelapp.api.dto.RoomSettingsDto;
import ru.ris.hotelapp.api.dto.UpdateRoomSettingsRequest;
import ru.ris.hotelapp.api.mapper.RoomMapper;
import ru.ris.hotelapp.config.CacheNames;
import ru.ris.hotelapp.domain.exception.EntityNotFoundException;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.entity.RoomSettingsEntity;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomRepository;
import ru.ris.hotelapp.infrastructure.persistence.jpa.repository.RoomSettingsRepository;

@Service
public class RoomSettingsService {

    private final RoomRepository roomRepository;
    private final RoomSettingsRepository roomSettingsRepository;
    private final RoomMapper roomMapper;

    public RoomSettingsService(RoomRepository roomRepository,
                               RoomSettingsRepository roomSettingsRepository,
                               RoomMapper roomMapper) {
        this.roomRepository = roomRepository;
        this.roomSettingsRepository = roomSettingsRepository;
        this.roomMapper = roomMapper;
    }

    // Кэш Redis отключён (см. ServiceCatalogService): record DTO + Jackson из кэша → 500.
    @Transactional(readOnly = true)
    public RoomSettingsDto getSettingsDtoForRoom(Long roomId) {
        return roomMapper.toDto(getSettingsForRoom(roomId));
    }

    @Transactional(readOnly = true)
    public RoomSettingsEntity getSettingsForRoom(Long roomId) {
        RoomEntity room = roomRepository.findById(roomId)
                .orElseThrow(() -> EntityNotFoundException.room(roomId));

        return roomSettingsRepository.findByRoom(room)
                .orElseGet(() -> RoomSettingsEntity.builder()
                        .room(room)
                        .doNotDisturb(false)
                        .build());
    }

    @CacheEvict(cacheNames = CacheNames.ROOM_SETTINGS, key = "#roomId")
    @Transactional
    public RoomSettingsEntity updateSettings(Long roomId, UpdateRoomSettingsRequest request) {
        RoomEntity room = roomRepository.findById(roomId)
                .orElseThrow(() -> EntityNotFoundException.room(roomId));

        RoomSettingsEntity settings = roomSettingsRepository.findByRoom(room)
                .orElseGet(() -> RoomSettingsEntity.builder()
                        .room(room)
                        .doNotDisturb(false)
                        .build());

        if (request.temperatureC() != null) {
            settings.setTemperatureC(request.temperatureC());
        }
        if (request.lightingLevel() != null) {
            settings.setLightingLevel(request.lightingLevel());
        }
        if (request.doNotDisturb() != null) {
            settings.setDoNotDisturb(request.doNotDisturb());
        }
        if (request.curtainsOpen() != null) {
            settings.setCurtainsOpen(request.curtainsOpen());
        }
        if (request.fanSpeed() != null) {
            settings.setFanSpeed(request.fanSpeed());
        }

        return roomSettingsRepository.save(settings);
    }
}

