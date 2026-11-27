package com.example.gestproducts.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

public record ApiError(
        @Schema(description = "Date de l'erreur", example = "2026-11-23T09:35:12Z")
        Instant timestamp,

        @Schema(description = "Code de statut HTTP", example = "404")
        int status,

        @Schema(description = "Code d'erreur de l'application", example = "PRODUCT_NOT_FOUND")
        String code,

        @Schema(description = "Message lisible", example = "Produit introuvable : id=99")
        String message,

        @Schema(description = "URI appelée", example = "/api/v1/products/99")
        String path,

        @Schema(description = "Champs invalides, liste vide si l'erreur ne vient pas de la validation")
        List<FieldViolation> violations
) {
}
