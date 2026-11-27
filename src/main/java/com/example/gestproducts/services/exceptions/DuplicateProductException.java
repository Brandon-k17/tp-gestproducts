package com.example.gestproducts.services.exceptions;

public class DuplicateProductException extends BusinessException {
    public DuplicateProductException(String sku) {
        super("DUPLICATE_SKU", "Un produit existe déjà avec la référence : " + sku);
    }
}
