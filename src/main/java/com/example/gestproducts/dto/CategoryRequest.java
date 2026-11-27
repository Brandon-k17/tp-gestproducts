package com.example.gestproducts.dto;

import com.example.gestproducts.utils.ProductConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @Schema(description = "Nom unique de la catégorie", example = "Informatique")
        @NotBlank
        @Size(max = ProductConstraints.CATEGORY_NAME_MAX_LENGTH)
        String name
) {
}
