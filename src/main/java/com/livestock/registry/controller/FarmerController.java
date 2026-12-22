
package com.livestock.registry.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.FarmerStatusRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.dto.response.ErrorResponse;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.service.FarmerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@ApiResponse(
    responseCode = "400",
    description = "Invalid request or validation failure",
    content = @Content(
        mediaType = "application/json",
        schema = @Schema(implementation = ErrorResponse.class)
    )
)
@ApiResponse(
    responseCode = "500",
    description = "Unexpected internal server error",
    content = @Content(
        mediaType = "application/json",
        schema = @Schema(implementation = ErrorResponse.class)
    )
)
@RestController
@RequestMapping("/api/v1/farmers")
@Tag(name = "Farmers", description = "Farmer management APIs")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    @Operation(summary = "Register a new farmer")
    @ApiResponse(
        responseCode = "201",
        description = "Resource created successfully"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Request completed successfully"
    )
    @ApiResponse(
        responseCode = "404",
        description = "Requested resource not found",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        )
    )
    @ApiResponse(
        responseCode = "409",
        description = "Duplicate resource",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        )
    )
    @ApiResponse(
        responseCode = "422",
        description = "Business rule violation",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = ErrorResponse.class)
        )
    )
    public ResponseEntity<FarmerResponse> createFarmer(
            @Valid @RequestBody FarmerRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmerService.createFarmer(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get farmer by ID")
    public ResponseEntity<FarmerResponse> getFarmerById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                farmerService.getFarmerById(id));
    }

    @GetMapping
    @Operation(summary = "List farmers with pagination and status filter")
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

    @PutMapping("/{id}")
    @Operation(summary = "Update farmer details")
    public ResponseEntity<FarmerResponse> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody FarmerRequest request) {

        return ResponseEntity.ok(
                farmerService.updateFarmer(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update farmer status")
    public ResponseEntity<FarmerResponse> updateFarmerStatus(
            @PathVariable Long id,
            @Valid @RequestBody FarmerStatusRequest request) {

        return ResponseEntity.ok(
                farmerService.updateFarmerStatus(id, request));
    }
}
