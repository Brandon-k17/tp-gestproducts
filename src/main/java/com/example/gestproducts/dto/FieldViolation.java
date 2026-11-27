package com.example.gestproducts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record FieldViolation(
        @Schema(description = "Champ en erreur", example = "price")
        String field,

        @Schema(description = "Raison de l'erreur", example = "doit être supérieur à 0")
        String message
) {
}
