package ru.ris.hotelapp.domain.model;

public enum RoomStatus {
    AVAILABLE,
    OCCUPIED,
    CLEANING,
    /** На ремонте (как в сидах БД). */
    MAINTENANCE,
    OUT_OF_SERVICE
}

