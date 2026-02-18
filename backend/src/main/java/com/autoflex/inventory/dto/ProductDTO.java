package com.autoflex.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public class ProductDTO {

    public Long id;

    @NotBlank(message = "Product code is required")
    public String code;

    @NotBlank(message = "Product name is required")
    public String name;

    @NotNull(message = "Product value is required")
    @Positive(message = "Product value must be positive")
    public BigDecimal value;

    public List<ProductRawMaterialDTO> rawMaterials;
}
