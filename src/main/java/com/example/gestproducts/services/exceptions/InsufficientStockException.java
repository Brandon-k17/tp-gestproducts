package com.example.gestproducts.services.exceptions;

public class InsufficientStockException extends BusinessException {
    public InsufficientStockException(int available, int delta) {
        super("INSUFFICIENT_STOCK", "Stock insuffisant : disponible=" + available + ", mouvement demandé=" + delta);
    }
}
