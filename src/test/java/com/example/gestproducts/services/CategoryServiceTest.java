package com.example.gestproducts.services;

import com.example.gestproducts.dto.CategoryRequest;
import com.example.gestproducts.dto.CategoryResponse;
import com.example.gestproducts.entities.Category;
import com.example.gestproducts.mappers.CategoryMapper;
import com.example.gestproducts.repositories.CategoryRepository;
import com.example.gestproducts.services.exceptions.DuplicateCategoryException;
import com.example.gestproducts.services.implementations.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Spy
    private CategoryMapper categoryMapper = Mappers.getMapper(CategoryMapper.class);

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void create_whenNameIsNew_returnsCategory() {
        when(categoryRepository.existsByNameIgnoreCase("Informatique")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(new Category(1L, "Informatique"));

        CategoryResponse response = categoryService.create(new CategoryRequest("Informatique"));

        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void create_whenNameAlreadyExists_throwsDuplicateCategoryException() {
        CategoryRequest request = new CategoryRequest("Informatique");
        when(categoryRepository.existsByNameIgnoreCase("Informatique")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.create(request))
                .isInstanceOf(DuplicateCategoryException.class);
    }
}
