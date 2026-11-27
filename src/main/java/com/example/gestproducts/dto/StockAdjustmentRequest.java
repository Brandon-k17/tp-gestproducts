package com.example.gestproducts.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(
        @Schema(description = "Quantité à ajouter (positif) ou à retirer (négatif), différente de 0", example = "-3")
        @NotNull
        Integer delta
) {
}
