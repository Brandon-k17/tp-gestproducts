package com.example.gestproducts.repositories;

import com.example.gestproducts.entities.Category;
import com.example.gestproducts.entities.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category computing;

    @BeforeEach
    void setUp() {
        computing = categoryRepository.save(new Category(null, "Informatique"));
        Category office = categoryRepository.save(new Category(null, "Bureau"));
        saveProduct("LAP-001", "Ordinateur portable", "349000", computing);
        saveProduct("MOU-001", "Souris sans fil", "8000", computing);
        saveProduct("CHA-001", "Chaise de bureau", "45000", office);
    }

    @Test
    void existsBySku_whenSkuExists_returnsTrue() {
        assertThat(productRepository.existsBySku("LAP-001")).isTrue();
    }

    @Test
    void existsBySku_whenSkuDoesNotExist_returnsFalse() {
        assertThat(productRepository.existsBySku("XXX-999")).isFalse();
    }

    @Test
    void search_whenNameIsPartial_findsProduct() {
        Page<Product> page = productRepository.search("portable", null, null, null, PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Product::getSku).containsExactly("LAP-001");
    }

    @Test
    void search_whenCategoryAndPriceRangeAreGiven_filtersProducts() {
        Page<Product> page = productRepository.search(null, computing.getId(),
                new BigDecimal("1000"), new BigDecimal("10000"), PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Product::getSku).containsExactly("MOU-001");
    }

    @Test
    void search_whenPagedAndSortedByPrice_returnsRequestedPage() {
        PageRequest firstPage = PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "price"));

        Page<Product> page = productRepository.search(null, null, null, null, firstPage);

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).extracting(Product::getSku).containsExactly("LAP-001", "CHA-001");
    }

    private void saveProduct(String sku, String name, String price, Category category) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setPrice(new BigDecimal(price));
        product.setQuantity(10);
        product.setCategory(category);
        productRepository.save(product);
    }
}
