package com.autoflex.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class ProductRawMaterialDTO {

    public Long id;

    @NotNull(message = "Raw material ID is required")
    public Long rawMaterialId;

    public String rawMaterialName;

    @NotNull(message = "Required quantity is required")
    @Positive(message = "Required quantity must be positive")
    public BigDecimal requiredQuantity;
}
