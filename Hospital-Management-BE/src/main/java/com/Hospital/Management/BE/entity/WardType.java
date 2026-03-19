package com.Hospital.Management.BE.entity;

public enum WardType {

    GENERAL(300.0),
    ICU(2000.0),
    PRIVATE(2500.0),
    SEMI_PRIVATE(1500.0),
    EMERGENCY(3000.0);

    private final double chargePerDay;

    WardType(double chargePerDay) {
        this.chargePerDay = chargePerDay;
    }

    public double getChargePerDay() {
        return chargePerDay;
    }
}
