package com.hms.billing_service.entity;

public enum TreatmentType {
    CONSULTATION(500.0),
    XRAY(1000.0),
    BLOOD_TEST(800.0),
    SURGERY(25000.0);

    private final double basePrice;
    TreatmentType(double basePrice) { this.basePrice = basePrice; }
    public double getBasePrice() { return basePrice; }
}
