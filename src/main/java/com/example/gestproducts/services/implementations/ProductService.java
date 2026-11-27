package com.example.gestproducts.services.implementations;

import com.example.gestproducts.dto.ProductFilter;
import com.example.gestproducts.dto.ProductRequest;
import com.example.gestproducts.dto.ProductResponse;
import com.example.gestproducts.dto.StockAdjustmentRequest;
import com.example.gestproducts.entities.Category;
import com.example.gestproducts.entities.Product;
import com.example.gestproducts.mappers.ProductMapper;
import com.example.gestproducts.repositories.CategoryRepository;
import com.example.gestproducts.repositories.ProductRepository;
import com.example.gestproducts.services.exceptions.CategoryNotFoundException;
import com.example.gestproducts.services.exceptions.DuplicateProductException;
import com.example.gestproducts.services.exceptions.InsufficientStockException;
import com.example.gestproducts.services.exceptions.InvalidSortException;
import com.example.gestproducts.services.exceptions.InvalidStockAdjustmentException;
import com.example.gestproducts.services.exceptions.ProductNotFoundException;
import com.example.gestproducts.services.interfaces.ProductServiceInt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService implements ProductServiceInt {

    private static final Set<String> SORTABLE_FIELDS =
            Set.of("id", "sku", "name", "price", "quantity", "createdAt", "updatedAt");

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateProductException(request.sku());
        }
        Product product = productMapper.toEntity(request);
        product.setCategory(getCategory(request.categoryId()));
        Product saved = productRepository.save(product);
        log.info("Produit créé : id={}", saved.getId());
        return productMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return productMapper.toDTO(getProduct(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(ProductFilter filter, Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new InvalidSortException(order.getProperty());
            }
        }
        return productRepository
                .search(filter.name(), filter.categoryId(), filter.minPrice(), filter.maxPrice(), pageable)
                .map(productMapper::toDTO);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        checkSkuNotUsedByAnotherProduct(request.sku(), id);
        Category category = getCategory(request.categoryId());
        productMapper.updateEntity(request, product);
        product.setCategory(category);

        return productMapper.toDTO(productRepository.saveAndFlush(product));
    }

    @Override
    @Transactional
    public ProductResponse adjustStock(Long id, StockAdjustmentRequest request) {
        int delta = request.delta();
        if (delta == 0) {
            throw new InvalidStockAdjustmentException();
        }
        Product product = getProduct(id);
        int newQuantity = product.getQuantity() + delta;
        if (newQuantity < 0) {
            throw new InsufficientStockException(product.getQuantity(), delta);
        }
        product.setQuantity(newQuantity);
        return productMapper.toDTO(productRepository.saveAndFlush(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        productRepository.delete(getProduct(id));
        log.info("Produit supprimé : id={}", id);
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private void checkSkuNotUsedByAnotherProduct(String sku, Long id) {
        boolean usedByAnother = productRepository.findBySku(sku)
                .filter(product -> !product.getId().equals(id))
                .isPresent();
        if (usedByAnother) {
            throw new DuplicateProductException(sku);
        }
    }
}
