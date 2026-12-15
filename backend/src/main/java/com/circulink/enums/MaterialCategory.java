package com.circulink.enums;

import java.math.BigDecimal;

public enum MaterialCategory {
    PLASTIC("Recyclable Plastics", new BigDecimal("15.00"), new BigDecimal("1.500")),
    PAPER("Waste Paper & Cardboard", new BigDecimal("12.00"), new BigDecimal("1.200")),
    METAL("Scrap Metal & Aluminum", new BigDecimal("45.00"), new BigDecimal("4.000")),
    GLASS("Glass Bottles & Jars", new BigDecimal("8.00"), new BigDecimal("0.500")),
    E_WASTE("Electronic Waste (E-Waste)", new BigDecimal("80.00"), new BigDecimal("6.500"));

    private final String defaultName;
    private final BigDecimal defaultPricePerKg;
    private final BigDecimal defaultCo2FactorPerKg;

    MaterialCategory(String defaultName, BigDecimal defaultPricePerKg, BigDecimal defaultCo2FactorPerKg) {
        this.defaultName = defaultName;
        this.defaultPricePerKg = defaultPricePerKg;
        this.defaultCo2FactorPerKg = defaultCo2FactorPerKg;
    }

    public String getDefaultName() {
        return defaultName;
    }

    public BigDecimal getDefaultPricePerKg() {
        return defaultPricePerKg;
    }

    public BigDecimal getDefaultCo2FactorPerKg() {
        return defaultCo2FactorPerKg;
    }
}
