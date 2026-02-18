package com.autoflex.inventory.service;

import com.autoflex.inventory.dto.ProductionSuggestionDTO;
import com.autoflex.inventory.entity.Product;
import com.autoflex.inventory.entity.ProductRawMaterial;
import com.autoflex.inventory.entity.RawMaterial;
import com.autoflex.inventory.repository.ProductRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@QuarkusTest
class ProductionServiceTest {

    @Inject
    ProductionService productionService;

    @InjectMock
    ProductRepository productRepository;

    private RawMaterial wood;
    private RawMaterial steel;
    private RawMaterial plastic;

    @BeforeEach
    void setUp() {
        wood = createRawMaterial(1L, "Wood", new BigDecimal("100"));
        steel = createRawMaterial(2L, "Steel", new BigDecimal("50"));
        plastic = createRawMaterial(3L, "Plastic", new BigDecimal("200"));
    }

    @Test
    void shouldReturnEmptyWhenNoProducts() {
        when(productRepository.listAll()).thenReturn(Collections.emptyList());

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertTrue(result.items.isEmpty());
        assertEquals(BigDecimal.ZERO, result.totalValue);
    }

    @Test
    void shouldReturnEmptyWhenProductsHaveNoRawMaterials() {
        Product product = createProduct(1L, "Chair", new BigDecimal("150.00"));
        product.rawMaterials = Collections.emptyList();

        when(productRepository.listAll()).thenReturn(List.of(product));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertTrue(result.items.isEmpty());
    }

    @Test
    void shouldCalculateSingleProduct() {
        // Product: Table costs 200, needs 10 Wood and 5 Steel
        // Stock: 100 Wood, 50 Steel
        // Expected: 10 tables (limited by 100/10 = 10 wood, 50/5 = 10 steel)
        Product table = createProduct(1L, "Table", new BigDecimal("200.00"));
        table.rawMaterials = List.of(
                createPRM(1L, table, wood, new BigDecimal("10")),
                createPRM(2L, table, steel, new BigDecimal("5"))
        );

        when(productRepository.listAll()).thenReturn(List.of(table));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertEquals(1, result.items.size());
        assertEquals(10, result.items.get(0).producibleQuantity);
        assertEquals(0, new BigDecimal("2000.00").compareTo(result.totalValue));
    }

    @Test
    void shouldPrioritizeHigherValueProducts() {
        // Expensive Chair: $300, needs 20 Wood
        // Cheap Stool: $50, needs 10 Wood
        // Stock: 100 Wood
        // Expected: 5 Chairs (100/20), then 0 Stools (0 wood left)
        Product expensiveChair = createProduct(1L, "Expensive Chair", new BigDecimal("300.00"));
        expensiveChair.rawMaterials = List.of(
                createPRM(1L, expensiveChair, wood, new BigDecimal("20"))
        );

        Product cheapStool = createProduct(2L, "Cheap Stool", new BigDecimal("50.00"));
        cheapStool.rawMaterials = List.of(
                createPRM(2L, cheapStool, wood, new BigDecimal("10"))
        );

        when(productRepository.listAll()).thenReturn(List.of(cheapStool, expensiveChair));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertEquals(1, result.items.size());
        assertEquals("Expensive Chair", result.items.get(0).productName);
        assertEquals(5, result.items.get(0).producibleQuantity);
        assertEquals(0, new BigDecimal("1500.00").compareTo(result.totalValue));
    }

    @Test
    void shouldProduceMultipleProductsWhenStockAllows() {
        // Product A: $500, needs 30 Wood, 20 Steel
        // Product B: $100, needs 10 Wood, 5 Plastic
        // Stock: 100 Wood, 50 Steel, 200 Plastic
        // Expected: 2 of Product A (limited by 50/20=2 steel), then 4 of B (40 wood left / 10 = 4)
        Product productA = createProduct(1L, "Product A", new BigDecimal("500.00"));
        productA.rawMaterials = List.of(
                createPRM(1L, productA, wood, new BigDecimal("30")),
                createPRM(2L, productA, steel, new BigDecimal("20"))
        );

        Product productB = createProduct(2L, "Product B", new BigDecimal("100.00"));
        productB.rawMaterials = List.of(
                createPRM(3L, productB, wood, new BigDecimal("10")),
                createPRM(4L, productB, plastic, new BigDecimal("5"))
        );

        when(productRepository.listAll()).thenReturn(List.of(productB, productA));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertEquals(2, result.items.size());

        // First item should be Product A (higher value, prioritized)
        assertEquals("Product A", result.items.get(0).productName);
        assertEquals(2, result.items.get(0).producibleQuantity);

        // Second item should be Product B with remaining stock
        assertEquals("Product B", result.items.get(1).productName);
        assertEquals(4, result.items.get(1).producibleQuantity);

        // Total: 2*500 + 4*100 = 1400
        assertEquals(0, new BigDecimal("1400.00").compareTo(result.totalValue));
    }

    @Test
    void shouldReturnZeroWhenInsufficientStock() {
        // Product needs 200 Wood, but only 100 available
        Product product = createProduct(1L, "Big Table", new BigDecimal("1000.00"));
        RawMaterial lowWood = createRawMaterial(1L, "Wood", new BigDecimal("5"));
        product.rawMaterials = List.of(
                createPRM(1L, product, lowWood, new BigDecimal("10"))
        );

        when(productRepository.listAll()).thenReturn(List.of(product));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertTrue(result.items.isEmpty());
        assertEquals(BigDecimal.ZERO, result.totalValue);
    }

    @Test
    void shouldHandleDecimalQuantitiesWithFloor() {
        // Stock: 25 Wood, needs 10 per unit -> floor(25/10) = 2
        Product product = createProduct(1L, "Widget", new BigDecimal("75.50"));
        RawMaterial limitedWood = createRawMaterial(1L, "Wood", new BigDecimal("25"));
        product.rawMaterials = List.of(
                createPRM(1L, product, limitedWood, new BigDecimal("10"))
        );

        when(productRepository.listAll()).thenReturn(List.of(product));

        ProductionSuggestionDTO result = productionService.calculateProductionSuggestion();

        assertEquals(1, result.items.size());
        assertEquals(2, result.items.get(0).producibleQuantity);
        assertEquals(0, new BigDecimal("151.00").compareTo(result.totalValue));
    }

    // --- Helper Methods ---

    private Product createProduct(Long id, String name, BigDecimal value) {
        Product p = new Product();
        p.id = id;
        p.code = "PROD-" + id;
        p.name = name;
        p.value = value;
        p.rawMaterials = new ArrayList<>();
        return p;
    }

    private RawMaterial createRawMaterial(Long id, String name, BigDecimal stockQuantity) {
        RawMaterial rm = new RawMaterial();
        rm.id = id;
        rm.code = "RM-" + id;
        rm.name = name;
        rm.stockQuantity = stockQuantity;
        return rm;
    }

    private ProductRawMaterial createPRM(Long id, Product product, RawMaterial rawMaterial, BigDecimal requiredQuantity) {
        ProductRawMaterial prm = new ProductRawMaterial();
        prm.id = id;
        prm.product = product;
        prm.rawMaterial = rawMaterial;
        prm.requiredQuantity = requiredQuantity;
        return prm;
    }
}
