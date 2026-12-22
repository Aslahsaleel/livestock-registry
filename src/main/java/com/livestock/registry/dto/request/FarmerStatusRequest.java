package com.livestock.registry.dto.request;

import com.livestock.registry.enums.FarmerStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record FarmerStatusRequest(

    @Schema(description = "New status of the farmer",
            example = "INACTIVE")
    @NotNull(message = "Status is required")
    FarmerStatus status

) {
}