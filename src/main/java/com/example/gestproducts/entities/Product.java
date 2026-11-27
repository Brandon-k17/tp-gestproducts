package com.example.gestproducts.entities;

import com.example.gestproducts.utils.ProductConstraints;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = ProductConstraints.SKU_MAX_LENGTH)
    private String sku;

    @Column(nullable = false, length = ProductConstraints.NAME_MAX_LENGTH)
    private String name;

    @Column(length = ProductConstraints.DESCRIPTION_MAX_LENGTH)
    private String description;

    @Column(nullable = false,
            precision = ProductConstraints.PRICE_INTEGER_DIGITS + ProductConstraints.PRICE_DECIMALS,
            scale = ProductConstraints.PRICE_DECIMALS)
    private BigDecimal price;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
}
