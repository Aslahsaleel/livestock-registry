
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
