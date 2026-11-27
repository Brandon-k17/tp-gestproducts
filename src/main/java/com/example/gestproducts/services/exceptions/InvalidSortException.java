package com.example.gestproducts.services.exceptions;

public class InvalidSortException extends BusinessException {
    public InvalidSortException(String field) {
        super("INVALID_SORT", "Tri impossible sur le champ : " + field);
    }
}
