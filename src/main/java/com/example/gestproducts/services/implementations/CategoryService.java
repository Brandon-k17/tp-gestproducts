package com.example.gestproducts.services.implementations;

import com.example.gestproducts.dto.CategoryRequest;
import com.example.gestproducts.dto.CategoryResponse;
import com.example.gestproducts.entities.Category;
import com.example.gestproducts.mappers.CategoryMapper;
import com.example.gestproducts.repositories.CategoryRepository;
import com.example.gestproducts.services.exceptions.DuplicateCategoryException;
import com.example.gestproducts.services.interfaces.CategoryServiceInt;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryServiceInt {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateCategoryException(request.name());
        }
        Category category = categoryMapper.toEntity(request);
        return categoryMapper.toDTO(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryMapper.toDTOList(categoryRepository.findAll(Sort.by("name")));
    }
}
