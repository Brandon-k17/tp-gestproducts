package com.example.gestproducts.services.exceptions;

public class DuplicateCategoryException extends BusinessException {
    public DuplicateCategoryException(String name) {
        super("DUPLICATE_CATEGORY", "Une catégorie existe déjà avec le nom : " + name);
    }
}
