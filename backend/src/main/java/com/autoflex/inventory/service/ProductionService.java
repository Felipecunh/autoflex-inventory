package com.autoflex.inventory.service;

import com.autoflex.inventory.dto.ProductionSuggestionDTO;
import com.autoflex.inventory.dto.ProductionSuggestionDTO.MaterialUsageDTO;
import com.autoflex.inventory.dto.ProductionSuggestionDTO.ProductionItemDTO;
import com.autoflex.inventory.entity.Product;
import com.autoflex.inventory.entity.ProductRawMaterial;
import com.autoflex.inventory.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductionService {

    @Inject
    ProductRepository productRepository;

    /**
     * Calculates which products can be produced with available raw materials in stock.
     *
     * Uses a greedy algorithm that prioritizes products by highest value first,
     * since a raw material can be used in multiple products.
     *
     * Algorithm:
     * 1. Load all products with their raw material requirements, sorted by value DESC
     * 2. Maintain a working copy of current stock quantities
     * 3. For each product (highest value first):
     *    a. Calculate max producible units = min(stock[material] / required[material]) for all materials
     *    b. If producible > 0, deduct consumed materials from working stock
     *    c. Record the production suggestion
     * 4. Return list of producible products with quantities and total value
     */
    public ProductionSuggestionDTO calculateProductionSuggestion() {
        // Load all products that have raw materials associated
        List<Product> products = productRepository.listAll().stream()
                .filter(p -> p.rawMaterials != null && !p.rawMaterials.isEmpty())
                .sorted(Comparator.comparing((Product p) -> p.value).reversed())
                .collect(Collectors.toList());

        // Working copy of stock quantities (keyed by raw material ID)
        Map<Long, BigDecimal> availableStock = new HashMap<>();
        for (Product product : products) {
            for (ProductRawMaterial prm : product.rawMaterials) {
                availableStock.putIfAbsent(prm.rawMaterial.id, prm.rawMaterial.stockQuantity);
            }
        }

        List<ProductionItemDTO> items = new ArrayList<>();
        BigDecimal totalValue = BigDecimal.ZERO;

        for (Product product : products) {
            int maxProducible = calculateMaxProducible(product.rawMaterials, availableStock);

            if (maxProducible > 0) {
                // Build material usage details and track stock before/after
                List<MaterialUsageDTO> materialUsage = new ArrayList<>();

                for (ProductRawMaterial prm : product.rawMaterials) {
                    MaterialUsageDTO usage = new MaterialUsageDTO();
                    usage.rawMaterialId = prm.rawMaterial.id;
                    usage.rawMaterialName = prm.rawMaterial.name;
                    usage.requiredPerUnit = prm.requiredQuantity;
                    usage.totalRequired = prm.requiredQuantity.multiply(BigDecimal.valueOf(maxProducible));
                    usage.stockBefore = availableStock.get(prm.rawMaterial.id);
                    usage.stockAfter = usage.stockBefore.subtract(usage.totalRequired);
                    materialUsage.add(usage);
                }

                // Deduct from available stock
                for (ProductRawMaterial prm : product.rawMaterials) {
                    BigDecimal consumed = prm.requiredQuantity.multiply(BigDecimal.valueOf(maxProducible));
                    BigDecimal remaining = availableStock.get(prm.rawMaterial.id).subtract(consumed);
                    availableStock.put(prm.rawMaterial.id, remaining);
                }

                ProductionItemDTO item = new ProductionItemDTO();
                item.productId = product.id;
                item.productName = product.name;
                item.productValue = product.value;
                item.producibleQuantity = maxProducible;
                item.subtotal = product.value.multiply(BigDecimal.valueOf(maxProducible));
                item.materialUsage = materialUsage;
                items.add(item);

                totalValue = totalValue.add(item.subtotal);
            }
        }

        ProductionSuggestionDTO suggestion = new ProductionSuggestionDTO();
        suggestion.items = items;
        suggestion.totalValue = totalValue;
        return suggestion;
    }

    /**
     * Calculates the maximum number of units that can be produced for a product
     * given the available stock of raw materials.
     *
     * The limiting factor is the raw material with the smallest ratio of
     * available stock to required quantity.
     */
    int calculateMaxProducible(List<ProductRawMaterial> requirements, Map<Long, BigDecimal> availableStock) {
        int maxUnits = Integer.MAX_VALUE;

        for (ProductRawMaterial prm : requirements) {
            BigDecimal available = availableStock.getOrDefault(prm.rawMaterial.id, BigDecimal.ZERO);

            if (available.compareTo(BigDecimal.ZERO) <= 0 || prm.requiredQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                return 0;
            }

            int units = available.divide(prm.requiredQuantity, 0, RoundingMode.FLOOR).intValue();
            maxUnits = Math.min(maxUnits, units);
        }

        return maxUnits == Integer.MAX_VALUE ? 0 : maxUnits;
    }
}
