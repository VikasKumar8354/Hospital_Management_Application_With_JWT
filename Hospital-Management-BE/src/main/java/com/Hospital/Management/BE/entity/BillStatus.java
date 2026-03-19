package com.Hospital.Management.BE.entity;

public enum BillStatus {
    GENERATED,   // Bill is created
    PENDING,     // Waiting for payment
    PAID,        // Bill paid
    CANCELLED,   // Bill cancelled
    REFUNDED     // Payment refunded
}