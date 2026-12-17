package com.circulink.service;

import com.circulink.dto.MaterialDto;
import com.circulink.exception.ResourceNotFoundException;
import com.circulink.model.Material;
import com.circulink.repository.MaterialRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;

    public MaterialService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    public List<MaterialDto> getAllActiveMaterials() {
        return materialRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    public Material getEntityById(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Material", id));
    }

    public MaterialDto getMaterialById(Long id) {
        return toDto(getEntityById(id));
    }

    public BigDecimal estimateValue(Long materialId, BigDecimal weightKg) {
        return getEntityById(materialId).calculateValue(weightKg);
    }

    private MaterialDto toDto(Material m) {
        return new MaterialDto(
                m.getId(),
                m.getName(),
                m.getCategory(),
                m.getPricePerKg(),
                m.getCo2FactorPerKg(),
                m.getDescription(),
                m.isActive()
        );
    }
}
