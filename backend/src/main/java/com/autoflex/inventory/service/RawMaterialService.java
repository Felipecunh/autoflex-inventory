package com.autoflex.inventory.service;

import com.autoflex.inventory.dto.RawMaterialDTO;
import com.autoflex.inventory.entity.RawMaterial;
import com.autoflex.inventory.exception.ResourceNotFoundException;
import com.autoflex.inventory.mapper.EntityMapper;
import com.autoflex.inventory.repository.RawMaterialRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class RawMaterialService {

    @Inject
    RawMaterialRepository rawMaterialRepository;

    @Inject
    EntityMapper mapper;

    public List<RawMaterialDTO> listAll() {
        return rawMaterialRepository.listAll().stream()
                .map(mapper::toRawMaterialDTO)
                .collect(Collectors.toList());
    }

    public RawMaterialDTO findById(Long id) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("RawMaterial", id);
        }
        return mapper.toRawMaterialDTO(rawMaterial);
    }

    @Transactional
    public RawMaterialDTO create(RawMaterialDTO dto) {
        RawMaterial rawMaterial = mapper.toRawMaterialEntity(dto);
        rawMaterialRepository.persist(rawMaterial);
        return mapper.toRawMaterialDTO(rawMaterial);
    }

    @Transactional
    public RawMaterialDTO update(Long id, RawMaterialDTO dto) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("RawMaterial", id);
        }
        rawMaterial.code = dto.code;
        rawMaterial.name = dto.name;
        rawMaterial.stockQuantity = dto.stockQuantity;
        rawMaterialRepository.persist(rawMaterial);
        return mapper.toRawMaterialDTO(rawMaterial);
    }

    @Transactional
    public void delete(Long id) {
        RawMaterial rawMaterial = rawMaterialRepository.findById(id);
        if (rawMaterial == null) {
            throw new ResourceNotFoundException("RawMaterial", id);
        }
        rawMaterialRepository.delete(rawMaterial);
    }
}
