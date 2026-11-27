package com.example.gestproducts.mappers;

import com.example.gestproducts.dto.CategoryRequest;
import com.example.gestproducts.dto.CategoryResponse;
import com.example.gestproducts.entities.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toDTO(Category category);

    @Mapping(target = "id", ignore = true)
    Category toEntity(CategoryRequest request);

    List<CategoryResponse> toDTOList(List<Category> categories);
}
