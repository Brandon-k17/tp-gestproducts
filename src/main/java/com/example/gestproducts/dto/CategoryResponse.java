package com.example.gestproducts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CategoryResponse(
        @Schema(description = "Identifiant de la catégorie", example = "1")
        Long id,

        @Schema(description = "Nom de la catégorie", example = "Informatique")
        String name
) {
}
