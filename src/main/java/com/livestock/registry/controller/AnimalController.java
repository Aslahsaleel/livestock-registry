
package com.livestock.registry.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.livestock.registry.dto.request.AnimalRequest;
import com.livestock.registry.dto.response.AnimalResponse;
import com.livestock.registry.dto.response.PageResponse;
import com.livestock.registry.enums.AnimalStatus;
import com.livestock.registry.enums.Species;
import com.livestock.registry.service.AnimalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@RestController
@RequestMapping(
        value = "/api/v1/animals",
        produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(name = "Animals", description = "Animal management APIs")
@ApiResponse(
        responseCode = "400",
        ref = "#/components/responses/BadRequest")
@ApiResponse(
        responseCode = "500",
        ref = "#/components/responses/InternalServerError")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    // Register a new animal

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Register a new animal")
    @ApiResponse(
            responseCode = "201",
            description = "Animal registered successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    @ApiResponse(
            responseCode = "409",
            ref = "#/components/responses/Conflict")
    @ApiResponse(
            responseCode = "422",
            ref = "#/components/responses/UnprocessableEntity")
    public ResponseEntity<AnimalResponse> createAnimal(
            @Valid @RequestBody AnimalRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(animalService.createAnimal(request));
    }

    // Get animal by ID

    @GetMapping("/{id}")
    @Operation(summary = "Get animal by ID")
    @ApiResponse(
            responseCode = "200",
            description = "Animal retrieved successfully")
    @ApiResponse(
            responseCode = "404",
            ref = "#/components/responses/NotFound")
    public ResponseEntity<AnimalResponse> getAnimalById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                animalService.getAnimalById(id));
    }

    // List animals with filters and pagination

    @GetMapping
    @Operation(summary = "List animals with optional filters and pagination")
    @ApiResponse(
            responseCode = "200",
            description = "Animals retrieved successfully")
    public ResponseEntity<PageResponse<AnimalResponse>> getAllAnimals(

            @RequestParam(required = false)
            Long farmerId,

            @RequestParam(required = false)
            Species species,

            @RequestParam(required = false)
            AnimalStatus status,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page must be non-negative")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Size must be at least 1")
            @Max(value = 100, message = "Size must not exceed 100")
            int size) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("id").ascending());

        return ResponseEntity.ok(
                animalService.getAllAnimals(
                        farmerId, species, status, pageable));
    }
}
