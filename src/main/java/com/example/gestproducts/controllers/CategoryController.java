package com.example.gestproducts.controllers;

import com.example.gestproducts.dto.CategoryRequest;
import com.example.gestproducts.dto.CategoryResponse;
import com.example.gestproducts.services.interfaces.CategoryServiceInt;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Catégories", description = "Gestion des catégories de produits")
public class CategoryController {
    private final CategoryServiceInt categoryService;

    @Operation(summary = "Créer une catégorie")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return categoryService.create(request);
    }

    @Operation(summary = "Lister les catégories")
    @GetMapping
    public List<CategoryResponse> findAll() {
        return categoryService.findAll();
    }
}
