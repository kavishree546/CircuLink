package com.circulink.controller;

import com.circulink.dto.MaterialDto;
import com.circulink.service.MaterialService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/materials")
@Tag(name = "Materials", description = "Recyclable material catalog and automatic valuation")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    @Operation(summary = "List all active recyclable material categories and rates")
    public ResponseEntity<List<MaterialDto>> getMaterials() {
        return ResponseEntity.ok(materialService.getAllActiveMaterials());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a material category by ID")
    public ResponseEntity<MaterialDto> getMaterial(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.getMaterialById(id));
    }

    @GetMapping("/{id}/estimate")
    @Operation(summary = "Calculate estimated value and CO2 savings for a given weight")
    public ResponseEntity<Map<String, Object>> estimate(@PathVariable Long id,
                                                        @RequestParam BigDecimal weightKg) {
        var mat = materialService.getEntityById(id);
        return ResponseEntity.ok(Map.of(
                "materialId", mat.getId(),
                "materialName", mat.getName(),
                "weightKg", weightKg,
                "estimatedValue", mat.calculateValue(weightKg),
                "estimatedCo2SavedKg", mat.calculateCo2Saved(weightKg)
        ));
    }
}
