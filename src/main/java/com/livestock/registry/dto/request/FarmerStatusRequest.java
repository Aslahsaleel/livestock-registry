
package com.livestock.registry.dto.request;

import com.livestock.registry.enums.FarmerStatus;

import jakarta.validation.constraints.NotNull;

public record FarmerStatusRequest(

    @NotNull(message = "Status is required")
    FarmerStatus status

) {
}
