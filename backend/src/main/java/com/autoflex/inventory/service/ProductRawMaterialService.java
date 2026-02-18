package com.autoflex.inventory.service;

import com.autoflex.inventory.dto.ProductRawMaterialDTO;
import com.autoflex.inventory.entity.Product;
import com.autoflex.inventory.entity.ProductRawMaterial;
import com.autoflex.inventory.entity.RawMaterial;
import com.autoflex.inventory.exception.ResourceNotFoundException;
import com.autoflex.inventory.mapper.EntityMapper;
import com.autoflex.inventory.repository.ProductRawMaterialRepository;
import com.autoflex.inventory.repository.ProductRepository;
import com.autoflex.inventory.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductRawMaterialService {

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    @Inject
    ProductRepository productRepository;

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    EntityMapper mapper;

    public List<ProductRawMaterialDTO> findByProductId(Long productId) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product", productId);
        }
        return productRawMaterialRepository.findByProductId(productId).stream()
                .map(mapper::toProductRawMaterialDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductRawMaterialDTO addRawMaterialToProduct(Long productId, ProductRawMaterialDTO dto) {
        Product product = productRepository.findById(productId);
        if (product == null) {
            throw new ResourceNotFoundException("Product", productId);
        }

        RawMaterial rawMaterial = rawMaterialRepository.findById(dto.rawMaterialId);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("RawMaterial", dto.rawMaterialId);
        }

        // Check if association already exists
        ProductRawMaterial existing = productRawMaterialRepository
                .findByProductIdAndRawMaterialId(productId, dto.rawMaterialId);
        if (existing != null) {
            throw new IllegalArgumentException(
                    "Raw material '" + rawMaterial.name + "' is already associated with this product");
        }

        ProductRawMaterial prm = new ProductRawMaterial();
        prm.product = product;
        prm.rawMaterial = rawMaterial;
        prm.requiredQuantity = dto.requiredQuantity;
        productRawMaterialRepository.persist(prm);

        return mapper.toProductRawMaterialDTO(prm);
    }

    @Transactional
    public ProductRawMaterialDTO updateQuantity(Long productId, Long id, ProductRawMaterialDTO dto) {
        ProductRawMaterial prm = productRawMaterialRepository.findById(id);
        if (prm == null || !prm.product.id.equals(productId)) {
            throw new ResourceNotFoundException("ProductRawMaterial", id);
        }
        prm.requiredQuantity = dto.requiredQuantity;
        productRawMaterialRepository.persist(prm);
        return mapper.toProductRawMaterialDTO(prm);
    }

    @Transactional
    public void removeRawMaterialFromProduct(Long productId, Long id) {
        ProductRawMaterial prm = productRawMaterialRepository.findById(id);
        if (prm == null || !prm.product.id.equals(productId)) {
            throw new ResourceNotFoundException("ProductRawMaterial", id);
        }
        productRawMaterialRepository.delete(prm);
    }
}
