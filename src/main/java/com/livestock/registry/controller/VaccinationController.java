
package com.livestock.registry.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.VaccinationResponse;
import com.livestock.registry.service.VaccinationService;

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
@RequestMapping("/api/v1/animals/{id}/vaccinations")
@Tag(name = "Vaccinations", description = "Animal vaccination APIs")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(
            VaccinationService vaccinationService) {

        this.vaccinationService = vaccinationService;
    }

    @PostMapping
    @Operation(summary = "Record an animal vaccination")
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
    public ResponseEntity<VaccinationResponse> createVaccination(
            @PathVariable Long id,
            @Valid @RequestBody VaccinationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaccinationService.createVaccination(
                        id, request));
    }

    @GetMapping
    @Operation(summary = "Get vaccination history, newest first")
    public ResponseEntity<List<VaccinationResponse>> getVaccinationHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vaccinationService.getVaccinationHistory(id));
    }
}
