package ru.ris.hotelapp.api.dto;

public record AdminSummaryDto(
        long roomsTotal,
        long guestsTotal,
        long servicesActive,
        long servicesTotal,
        long openSupportRequests,
        long ordersInProgress,
        long ordersTotal
) {
}
