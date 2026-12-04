package com.ambulink.dto;

import com.ambulink.entity.AmbulanceStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AmbulanceRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 100) String city,
        @NotNull AmbulanceStatus status,
        @DecimalMin("-90.0") @DecimalMax("90.0") Double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") Double longitude
) {
}
