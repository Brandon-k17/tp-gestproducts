package com.example.gestproducts.controllers;

import com.example.gestproducts.dto.ApiError;
import com.example.gestproducts.dto.FieldViolation;
import com.example.gestproducts.services.exceptions.BusinessException;
import com.example.gestproducts.services.exceptions.CategoryNotFoundException;
import com.example.gestproducts.services.exceptions.DuplicateCategoryException;
import com.example.gestproducts.services.exceptions.DuplicateProductException;
import com.example.gestproducts.services.exceptions.InsufficientStockException;
import com.example.gestproducts.services.exceptions.InvalidSortException;
import com.example.gestproducts.services.exceptions.InvalidStockAdjustmentException;
import com.example.gestproducts.services.exceptions.ProductNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.List;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ProductNotFoundException.class, CategoryNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ApiError> handleNotFound(BusinessException ex, HttpServletRequest request) {
        return warn(HttpStatus.NOT_FOUND, ex.getCode(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler({DuplicateProductException.class, DuplicateCategoryException.class,
            InsufficientStockException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ApiError> handleConflict(BusinessException ex, HttpServletRequest request) {
        return warn(HttpStatus.CONFLICT, ex.getCode(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler({InvalidStockAdjustmentException.class, InvalidSortException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiError> handleBadRequest(BusinessException ex, HttpServletRequest request) {
        return warn(HttpStatus.BAD_REQUEST, ex.getCode(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldViolation> violations = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldViolation(error.getField(), error.getDefaultMessage()))
                .toList();
        return warn(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Données invalides", request, violations);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return warn(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", "Corps de requête illisible", request, List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                       HttpServletRequest request) {
        String message = "Valeur invalide pour le paramètre : " + ex.getName();
        return warn(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER", message, request, List.of());
    }

    // Sans ce handler, une URL inconnue ou un verbe non supporté deviendrait une erreur 500.
    @ExceptionHandler({NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class})
    public ResponseEntity<ApiError> handleSpringMvc(ErrorResponse ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return warn(status, status.name(), status.getReasonPhrase(), request, List.of());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Erreur inattendue sur {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Une erreur interne est survenue",
                request, List.of());
    }

    private ResponseEntity<ApiError> warn(HttpStatus status, String code, String message,
                                          HttpServletRequest request, List<FieldViolation> violations) {
        log.warn("{} {} uri={} : {}", status.value(), code, request.getRequestURI(), message);
        return build(status, code, message, request, violations);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String code, String message,
                                           HttpServletRequest request, List<FieldViolation> violations) {
        ApiError error = new ApiError(Instant.now(), status.value(), code, message,
                request.getRequestURI(), violations);
        return ResponseEntity.status(status).body(error);
    }
}
