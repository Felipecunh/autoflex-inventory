package com.autoflex.inventory.service;

import com.autoflex.inventory.dto.ProductDTO;
import com.autoflex.inventory.entity.Product;
import com.autoflex.inventory.exception.ResourceNotFoundException;
import com.autoflex.inventory.mapper.EntityMapper;
import com.autoflex.inventory.repository.ProductRawMaterialRepository;
import com.autoflex.inventory.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProductService {

    @Inject
    ProductRepository productRepository;

    @Inject
    ProductRawMaterialRepository productRawMaterialRepository;

    @Inject
    EntityMapper mapper;

    public List<ProductDTO> listAll() {
        return productRepository.listAll().stream()
                .map(mapper::toProductDTO)
                .collect(Collectors.toList());
    }

    public ProductDTO findById(Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        return mapper.toProductDTO(product);
    }

    @Transactional
    public ProductDTO create(ProductDTO dto) {
        Product product = mapper.toProductEntity(dto);
        productRepository.persist(product);
        return mapper.toProductDTO(product);
    }

    @Transactional
    public ProductDTO update(Long id, ProductDTO dto) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        product.code = dto.code;
        product.name = dto.name;
        product.value = dto.value;
        productRepository.persist(product);
        return mapper.toProductDTO(product);
    }

    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        productRawMaterialRepository.deleteByProductId(id);
        productRepository.delete(product);
    }
}
