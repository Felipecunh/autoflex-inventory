package com.autoflex.inventory.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "product")
public class Product extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank(message = "Product code is required")
    @Column(nullable = false, unique = true)
    public String code;

    @NotBlank(message = "Product name is required")
    @Column(nullable = false)
    public String name;

    @NotNull(message = "Product value is required")
    @Positive(message = "Product value must be positive")
    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal value;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    public List<ProductRawMaterial> rawMaterials = new ArrayList<>();
}
