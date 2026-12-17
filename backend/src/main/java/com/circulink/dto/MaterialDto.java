package com.circulink.dto;

import com.circulink.enums.MaterialCategory;

import java.math.BigDecimal;

public class MaterialDto {

    private Long id;
    private String name;
    private MaterialCategory category;
    private BigDecimal pricePerKg;
    private BigDecimal co2FactorPerKg;
    private String description;
    private boolean active;

    public MaterialDto(Long id, String name, MaterialCategory category, BigDecimal pricePerKg,
                       BigDecimal co2FactorPerKg, String description, boolean active) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.pricePerKg = pricePerKg;
        this.co2FactorPerKg = co2FactorPerKg;
        this.description = description;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MaterialCategory getCategory() {
        return category;
    }

    public BigDecimal getPricePerKg() {
        return pricePerKg;
    }

    public BigDecimal getCo2FactorPerKg() {
        return co2FactorPerKg;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
