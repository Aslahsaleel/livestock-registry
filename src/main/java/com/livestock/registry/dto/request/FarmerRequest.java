package com.livestock.registry.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record FarmerRequest(

    @Schema(description = "Full name of the farmer",
            example = "Ramesh Kumar")
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100,
          message = "Name must be between 2 and 100 characters")
    String name,

    @Schema(description = "Unique 10-digit mobile number",
            example = "9876543210")
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9][0-9]{9}$",
             message = "must be a 10-digit number starting with 6-9")
    String mobile,

    @Schema(description = "Village of the farmer",
            example = "Rampur")
    @NotBlank(message = "Village is required")
    String village

) {
}