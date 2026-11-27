package com.example.gestproducts.controllers;

import com.example.gestproducts.dto.ProductRequest;
import com.example.gestproducts.dto.ProductResponse;
import com.example.gestproducts.dto.StockAdjustmentRequest;
import com.example.gestproducts.services.exceptions.InsufficientStockException;
import com.example.gestproducts.services.exceptions.ProductNotFoundException;
import com.example.gestproducts.services.interfaces.ProductServiceInt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasItems;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductServiceInt productService;

    @Test
    void create_whenRequestIsValid_returns201WithLocation() throws Exception {
        ProductResponse product = new ProductResponse(7L, "LAP-001", "Ordinateur portable", null,
                new BigDecimal("349000.00"), 12, "Informatique", null, null);
        when(productService.create(any(ProductRequest.class))).thenReturn(product);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "LAP-001", "name": "Ordinateur portable",
                                 "price": 349000.00, "quantity": 12, "categoryId": 1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/products/7"))
                .andExpect(jsonPath("$.sku").value("LAP-001"));
    }

    @Test
    void create_whenRequestIsInvalid_returns400WithViolations() throws Exception {
        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"sku": "lap 001", "name": "", "price": -5, "quantity": 1, "categoryId": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.violations[*].field", hasItems("sku", "name", "price")));
    }

    @Test
    void findById_whenNotFound_returns404WithApiError() throws Exception {
        when(productService.findById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/v1/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PRODUCT_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/api/v1/products/99"));
    }

    @Test
    void findById_whenIdIsNotNumeric_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/products/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_whenProductExists_returns204() throws Exception {
        mockMvc.perform(delete("/api/v1/products/7"))
                .andExpect(status().isNoContent());
    }

    @Test
    void adjustStock_whenStockIsInsufficient_returns409() throws Exception {
        when(productService.adjustStock(7L, new StockAdjustmentRequest(-50)))
                .thenThrow(new InsufficientStockException(12, -50));

        mockMvc.perform(patch("/api/v1/products/7/stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"delta\": -50}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STOCK"));
    }
}
