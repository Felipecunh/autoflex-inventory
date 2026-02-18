package com.autoflex.inventory.repository;

import com.autoflex.inventory.entity.ProductRawMaterial;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class ProductRawMaterialRepository implements PanacheRepository<ProductRawMaterial> {

    public List<ProductRawMaterial> findByProductId(Long productId) {
        return list("product.id", productId);
    }

    public ProductRawMaterial findByProductIdAndRawMaterialId(Long productId, Long rawMaterialId) {
        return find("product.id = ?1 and rawMaterial.id = ?2", productId, rawMaterialId).firstResult();
    }

    public void deleteByProductId(Long productId) {
        delete("product.id", productId);
    }
}
