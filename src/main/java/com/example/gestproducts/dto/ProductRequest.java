package com.example.gestproducts.dto;

import com.example.gestproducts.utils.ProductConstraints;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @Schema(description = "Référence unique du produit", example = "LAP-001")
        @NotBlank
        @Pattern(regexp = ProductConstraints.SKU_PATTERN, message = "format invalide")
        String sku,

        @Schema(description = "Nom du produit", example = "Ordinateur portable 15 pouces")
        @NotBlank
        @Size(min = ProductConstraints.NAME_MIN_LENGTH, max = ProductConstraints.NAME_MAX_LENGTH)
        String name,

        @Schema(description = "Description facultative", example = "8 Go de RAM, SSD 256 Go")
        @Size(max = ProductConstraints.DESCRIPTION_MAX_LENGTH)
        String description,

        @Schema(description = "Prix unitaire, strictement positif", example = "349000.00")
        @NotNull
        @Positive
        @Digits(integer = ProductConstraints.PRICE_INTEGER_DIGITS, fraction = ProductConstraints.PRICE_DECIMALS)
        BigDecimal price,

        @Schema(description = "Quantité en stock", example = "12")
        @NotNull
        @Min(0)
        Integer quantity,

        @Schema(description = "Identifiant d'une catégorie existante", example = "1")
        @NotNull
        Long categoryId
) {
}
