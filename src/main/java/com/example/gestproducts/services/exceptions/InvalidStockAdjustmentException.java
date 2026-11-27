package com.example.gestproducts.services.exceptions;

public class InvalidStockAdjustmentException extends BusinessException {
    public InvalidStockAdjustmentException() {
        super("INVALID_STOCK_ADJUSTMENT", "La quantité à ajuster doit être différente de 0");
    }
}
