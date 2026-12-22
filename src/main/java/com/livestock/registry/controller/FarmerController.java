
package com.livestock.registry.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.FarmerStatusRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.service.FarmerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@RestController
@RequestMapping(
        value = "/api/v1/farmers",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(name = "Farmers", description = "Farmer management APIs")
@ApiResponse(
        responseCode = "400",
        ref = "#/components/responses/BadRequest")
@ApiResponse(
        responseCode = "500",
        ref = "#/components/responses/InternalServerError")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Register a new farmer")
    @ApiResponse(
            responseCode = "201",
            description = "Farmer registered successfully")
    @ApiResponse(
            responseCode = "409",
            ref = "#/components/responses/Conflict")
    public ResponseEntity<FarmerResponse> createFarmer(
            @Valid @RequestBody FarmerRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmerService.createFarmer(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get farmer by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Farmer retrieved successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    public ResponseEntity<FarmerResponse> getFarmerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                farmerService.getFarmerById(id));
    }

    @GetMapping
    @Operation(summary = "List farmers with pagination and status filter")
    @ApiResponse(
            responseCode = "200",
            description = "Farmers retrieved successfully")
    public ResponseEntity<PageResponse<FarmerResponse>> getAllFarmers(

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page must be non-negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size must not exceed 100")
            int size,

            @RequestParam(required = false)
            FarmerStatus status) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("id").ascending());

        return ResponseEntity.ok(
                farmerService.getAllFarmers(status, pageable));
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(summary = "Update farmer details")
    @ApiResponse(
            responseCode = "200",
            description = "Farmer updated successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    @ApiResponse(
            responseCode = "409",
            ref = "#/components/responses/Conflict")
    public ResponseEntity<FarmerResponse> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody FarmerRequest request) {

        return ResponseEntity.ok(
                farmerService.updateFarmer(id, request));
    }

    @PatchMapping(
            value = "/{id}/status",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(summary = "Update farmer status")
    @ApiResponse(
            responseCode = "200",
            description = "Farmer status updated successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    @ApiResponse(
            responseCode = "422",
            ref = "#/components/responses/UnprocessableEntity")
    public ResponseEntity<FarmerResponse> updateFarmerStatus(
            @PathVariable Long id,
            @Valid @RequestBody FarmerStatusRequest request) {

        return ResponseEntity.ok(
                farmerService.updateFarmerStatus(id, request));
    }
}
