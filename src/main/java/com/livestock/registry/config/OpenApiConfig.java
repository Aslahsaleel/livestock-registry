
package com.livestock.registry.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.livestock.registry.dto.response.ErrorResponse;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI livestockOpenAPI() {

        Components components = new Components();

        // Register the error response schema and its nested schemas

        ModelConverters.getInstance()
        .readAll(ErrorResponse.class)
        .forEach(components::addSchemas);
        // Register reusable error responses

        components
                .addResponses(
                        "BadRequest",
                        errorResponse(
                                "Invalid request or validation failure"))
                .addResponses(
                        "NotFound",
                        errorResponse(
                                "Requested resource not found"))
                .addResponses(
                        "MethodNotAllowed",
                        errorResponse(
                                "HTTP method is not supported"))
                .addResponses(
                        "Conflict",
                        errorResponse(
                                "Duplicate resource or database constraint conflict"))
                .addResponses(
                        "UnprocessableEntity",
                        errorResponse(
                                "Business rule violation"))
                .addResponses(
                        "InternalServerError",
                        errorResponse(
                                "Unexpected internal server error"));

        return new OpenAPI()
                .info(new Info()
                        .title("Livestock Registry API")
                        .version("1.0")
                        .description(
                                "REST APIs for managing farmers, "
                                + "animals and vaccination records"))
                .components(components);
    }

    private ApiResponse errorResponse(String description) {

        return new ApiResponse()
                .description(description)
                .content(new Content()
                        .addMediaType(
                                "application/json",
                                new MediaType()
                                        .schema(new Schema<>()
                                                .$ref(
                                                        "#/components/schemas/ErrorResponse"))));
    }
}
