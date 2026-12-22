
package com.livestock.registry.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.livestock.registry.dto.request.VaccinationRequest;
import com.livestock.registry.dto.response.VaccinationResponse;
import com.livestock.registry.service.VaccinationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping(
        value = "/api/v1/animals/{id}/vaccinations",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(name = "Vaccinations", description = "Animal vaccination APIs")
@ApiResponse(
        responseCode = "400",
        ref = "#/components/responses/BadRequest")
@ApiResponse(
        responseCode = "500",
        ref = "#/components/responses/InternalServerError")
public class VaccinationController {

    private final VaccinationService vaccinationService;

    public VaccinationController(
            VaccinationService vaccinationService) {

        this.vaccinationService = vaccinationService;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Record an animal vaccination")
    @ApiResponse(
            responseCode = "201",
            description = "Vaccination recorded successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    @ApiResponse(
            responseCode = "422",
            ref = "#/components/responses/UnprocessableEntity")
    public ResponseEntity<VaccinationResponse> createVaccination(
            @PathVariable Long id,
            @Valid @RequestBody VaccinationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(vaccinationService.createVaccination(
                        id, request));
    }

    @GetMapping
    @Operation(summary = "Get vaccination history, newest first")
    @ApiResponse(
            responseCode = "200",
            description = "Vaccination history retrieved successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    public ResponseEntity<List<VaccinationResponse>> getVaccinationHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                vaccinationService.getVaccinationHistory(id));
    }
}
