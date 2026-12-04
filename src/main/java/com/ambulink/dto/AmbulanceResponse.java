package com.ambulink.dto;

import com.ambulink.entity.Ambulance;
import com.ambulink.entity.AmbulanceStatus;

import java.time.LocalDateTime;

public record AmbulanceResponse(
        Long id,
        String code,
        String city,
        AmbulanceStatus status,
        Double latitude,
        Double longitude,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AmbulanceResponse from(Ambulance ambulance) {
        return new AmbulanceResponse(
                ambulance.getId(),
                ambulance.getCode(),
                ambulance.getCity(),
                ambulance.getStatus(),
                ambulance.getLatitude(),
                ambulance.getLongitude(),
                ambulance.getCreatedAt(),
                ambulance.getUpdatedAt()
        );
    }
}
