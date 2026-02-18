package com.autoflex.inventory.dto;

import java.math.BigDecimal;
import java.util.List;

public class ProductionSuggestionDTO {

    public List<ProductionItemDTO> items;
    public BigDecimal totalValue;

    public static class ProductionItemDTO {
        public Long productId;
        public String productName;
        public BigDecimal productValue;
        public int producibleQuantity;
        public BigDecimal subtotal;
        public List<MaterialUsageDTO> materialUsage;
    }

    public static class MaterialUsageDTO {
        public Long rawMaterialId;
        public String rawMaterialName;
        public BigDecimal requiredPerUnit;
        public BigDecimal totalRequired;
        public BigDecimal stockBefore;
        public BigDecimal stockAfter;
    }
}
