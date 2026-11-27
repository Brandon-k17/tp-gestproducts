package com.example.gestproducts.services;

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
import com.example.gestproducts.services.implementations.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Spy
    private ProductMapper productMapper = Mappers.getMapper(ProductMapper.class);

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = new Category(1L, "Informatique");

        product = new Product();
        product.setId(7L);
        product.setSku("LAP-001");
        product.setName("Ordinateur portable");
        product.setPrice(new BigDecimal("349000.00"));
        product.setQuantity(12);
        product.setCategory(category);

        request = new ProductRequest("LAP-001", "Ordinateur 15 pouces", null, new BigDecimal("300000.00"), 5, 1L);
    }

    @Test
    void create_whenRequestIsValid_returnsProduct() {
        when(productRepository.existsBySku("LAP-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.create(request);

        assertThat(response.sku()).isEqualTo("LAP-001");
        assertThat(response.categoryName()).isEqualTo("Informatique");
    }

    @Test
    void create_whenSkuAlreadyExists_throwsDuplicateProductException() {
        when(productRepository.existsBySku("LAP-001")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(DuplicateProductException.class);
    }

    @Test
    void create_whenCategoryDoesNotExist_throwsCategoryNotFoundException() {
        when(productRepository.existsBySku("LAP-001")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void findById_whenProductExists_returnsProduct() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.findById(7L);

        assertThat(response.id()).isEqualTo(7L);
    }

    @Test
    void findById_whenProductDoesNotExist_throwsProductNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void update_whenRequestIsValid_replacesProductData() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(productRepository.findBySku("LAP-001")).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.saveAndFlush(product)).thenReturn(product);

        ProductResponse response = productService.update(7L, request);

        assertThat(response.name()).isEqualTo("Ordinateur 15 pouces");
        assertThat(response.quantity()).isEqualTo(5);
    }

    @Test
    void update_whenSkuBelongsToAnotherProduct_throwsDuplicateProductException() {
        Product other = new Product();
        other.setId(8L);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(productRepository.findBySku("LAP-001")).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> productService.update(7L, request))
                .isInstanceOf(DuplicateProductException.class);
    }

    @Test
    void findAll_whenSortIsValid_returnsPage() {
        ProductFilter noFilter = new ProductFilter(null, null, null, null);
        Pageable byPrice = PageRequest.of(0, 10, Sort.by("price"));
        when(productRepository.search(null, null, null, null, byPrice)).thenReturn(new PageImpl<>(List.of(product)));

        Page<ProductResponse> page = productService.findAll(noFilter, byPrice);

        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void findAll_whenSortFieldIsUnknown_throwsInvalidSortException() {
        ProductFilter noFilter = new ProductFilter(null, null, null, null);
        Pageable byColor = PageRequest.of(0, 10, Sort.by("couleur"));

        assertThatThrownBy(() -> productService.findAll(noFilter, byColor))
                .isInstanceOf(InvalidSortException.class);
    }

    @Test
    void delete_whenProductExists_deletesIt() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));

        productService.delete(7L);

        verify(productRepository).delete(product);
    }

    @Test
    void delete_whenProductDoesNotExist_throwsProductNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.delete(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void adjustStock_whenWithdrawalIsValid_decreasesQuantity() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(productRepository.saveAndFlush(product)).thenReturn(product);

        ProductResponse response = productService.adjustStock(7L, new StockAdjustmentRequest(-2));

        assertThat(response.quantity()).isEqualTo(10);
    }

    @Test
    void adjustStock_whenWithdrawalExceedsStock_throwsInsufficientStockException() {
        StockAdjustmentRequest withdrawal = new StockAdjustmentRequest(-13);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.adjustStock(7L, withdrawal))
                .isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void adjustStock_whenDeltaIsZero_throwsInvalidStockAdjustmentException() {
        StockAdjustmentRequest noChange = new StockAdjustmentRequest(0);

        assertThatThrownBy(() -> productService.adjustStock(7L, noChange))
                .isInstanceOf(InvalidStockAdjustmentException.class);
    }

    @Test
    void adjustStock_whenEntry_increasesQuantity() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(productRepository.saveAndFlush(product)).thenReturn(product);

        ProductResponse response = productService.adjustStock(7L, new StockAdjustmentRequest(8));

        assertThat(response.quantity()).isEqualTo(20);
    }
}
