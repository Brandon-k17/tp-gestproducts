package com.example.gestproducts.services.interfaces;

import com.example.gestproducts.dto.ProductFilter;
import com.example.gestproducts.dto.ProductRequest;
import com.example.gestproducts.dto.ProductResponse;
import com.example.gestproducts.dto.StockAdjustmentRequest;
import com.example.gestproducts.services.exceptions.CategoryNotFoundException;
import com.example.gestproducts.services.exceptions.DuplicateProductException;
import com.example.gestproducts.services.exceptions.InsufficientStockException;
import com.example.gestproducts.services.exceptions.InvalidSortException;
import com.example.gestproducts.services.exceptions.InvalidStockAdjustmentException;
import com.example.gestproducts.services.exceptions.ProductNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ProductServiceInt {

    ProductResponse create(ProductRequest request);

    ProductResponse findById(Long id);

    Page<ProductResponse> findAll(ProductFilter filter, Pageable pageable);

    ProductResponse update(Long id, ProductRequest request);

    ProductResponse adjustStock(Long id, StockAdjustmentRequest request);

    void delete(Long id);
}
