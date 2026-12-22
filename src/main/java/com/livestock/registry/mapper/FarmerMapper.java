
package com.livestock.registry.mapper;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.entity.Farmer;

public final class FarmerMapper {

    private FarmerMapper() {
    }

    public static Farmer toEntity(FarmerRequest request) {

        Farmer farmer = new Farmer();

        farmer.setName(request.name());
        farmer.setMobile(request.mobile());
        farmer.setVillage(request.village());

        return farmer;
    }

    public static FarmerResponse toResponse(Farmer farmer) {

        return new FarmerResponse(
            farmer.getId(),
            farmer.getName(),
            farmer.getMobile(),
            farmer.getVillage(),
            farmer.getStatus(),
            farmer.getCreatedAt()
        );
    }

    public static void updateEntity(
            Farmer farmer, FarmerRequest request) {

        farmer.setName(request.name());
        farmer.setMobile(request.mobile());
        farmer.setVillage(request.village());
    }
}
