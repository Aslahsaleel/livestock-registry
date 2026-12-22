
package com.livestock.registry.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.livestock.registry.dto.request.FarmerRequest;
import com.livestock.registry.dto.request.FarmerStatusRequest;
import com.livestock.registry.dto.response.FarmerResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.enums.FarmerStatus;
import com.livestock.registry.service.FarmerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import com.livestock.registry.dto.response.ErrorResponse;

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
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) FarmerStatus status) {

        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100");
        }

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
