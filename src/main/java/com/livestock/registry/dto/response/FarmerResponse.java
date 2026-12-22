
package com.livestock.registry.dto.response;

import java.time.LocalDateTime;

import com.livestock.registry.enums.FarmerStatus;

public record FarmerResponse(

    Long id,
    String name,
    String mobile,
    String village,
    FarmerStatus status,
    LocalDateTime createdAt

) {
}
