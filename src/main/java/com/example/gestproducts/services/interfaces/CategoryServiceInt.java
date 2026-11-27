package com.example.gestproducts.services.interfaces;

import com.example.gestproducts.dto.CategoryRequest;
import com.example.gestproducts.dto.CategoryResponse;
import com.example.gestproducts.services.exceptions.DuplicateCategoryException;

import java.util.List;


public interface CategoryServiceInt {

    CategoryResponse create(CategoryRequest request);

    List<CategoryResponse> findAll();
}
