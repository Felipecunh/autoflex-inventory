package com.autoflex.inventory.mapper;

import com.autoflex.inventory.dto.ProductDTO;
import com.autoflex.inventory.dto.ProductRawMaterialDTO;
import com.autoflex.inventory.dto.RawMaterialDTO;
import com.autoflex.inventory.entity.Product;
import com.autoflex.inventory.entity.ProductRawMaterial;
import com.autoflex.inventory.entity.RawMaterial;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.stream.Collectors;

@ApplicationScoped
public class EntityMapper {

    public ProductDTO toProductDTO(Product entity) {
        ProductDTO dto = new ProductDTO();
        dto.id = entity.id;
        dto.code = entity.code;
        dto.name = entity.name;
        dto.value = entity.value;
        if (entity.rawMaterials != null) {
            dto.rawMaterials = entity.rawMaterials.stream()
                    .map(this::toProductRawMaterialDTO)
                    .collect(Collectors.toList());
        }
        return dto;
    }

    public Product toProductEntity(ProductDTO dto) {
        Product entity = new Product();
        entity.id = dto.id;
        entity.code = dto.code;
        entity.name = dto.name;
        entity.value = dto.value;
        return entity;
    }

    public RawMaterialDTO toRawMaterialDTO(RawMaterial entity) {
        RawMaterialDTO dto = new RawMaterialDTO();
        dto.id = entity.id;
        dto.code = entity.code;
        dto.name = entity.name;
        dto.stockQuantity = entity.stockQuantity;
        return dto;
    }

    public RawMaterial toRawMaterialEntity(RawMaterialDTO dto) {
        RawMaterial entity = new RawMaterial();
        entity.id = dto.id;
        entity.code = dto.code;
        entity.name = dto.name;
        entity.stockQuantity = dto.stockQuantity;
        return entity;
    }

    public ProductRawMaterialDTO toProductRawMaterialDTO(ProductRawMaterial entity) {
        ProductRawMaterialDTO dto = new ProductRawMaterialDTO();
        dto.id = entity.id;
        dto.rawMaterialId = entity.rawMaterial.id;
        dto.rawMaterialName = entity.rawMaterial.name;
        dto.requiredQuantity = entity.requiredQuantity;
        return dto;
    }
}
