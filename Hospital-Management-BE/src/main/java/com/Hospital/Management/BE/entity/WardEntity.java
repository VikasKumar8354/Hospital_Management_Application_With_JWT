package com.Hospital.Management.BE.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Data
public class WardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private WardType wardType;

    private String roomNumber;

    private int totalBeds; // stored in DB

    @Column(length = 1000)
    private String bedNumbers; // CSV of all bed numbers

    @Column(length = 1000)
    private String occupiedBeds; // CSV of occupied bed numbers

    private String description;

    // ----------------------------
    // CSV helpers for bed management
    // ----------------------------

    public Set<String> getBedNumbersSet() {
        if (bedNumbers == null || bedNumbers.isEmpty()) return new HashSet<>();
        return Arrays.stream(bedNumbers.split(",")).collect(Collectors.toSet());
    }

    public void setBedNumbersSet(Set<String> beds) {
        this.bedNumbers = String.join(",", beds);
        this.totalBeds = beds.size(); // automatically update totalBeds
    }

    public Set<String> getOccupiedBedsSet() {
        if (occupiedBeds == null || occupiedBeds.isEmpty()) return new HashSet<>();
        return Arrays.stream(occupiedBeds.split(",")).collect(Collectors.toSet());
    }

    public void setOccupiedBedsSet(Set<String> beds) {
        this.occupiedBeds = String.join(",", beds);
    }

    // ----------------------------
    // Computed fields
    // ----------------------------

    @Transient // Not stored in DB
    public int getAvailableBeds() {
        return totalBeds - getOccupiedBedsSet().size();
    }

    @Transient
    public boolean isFull() {
        return getAvailableBeds() == 0;
    }

    @Transient
    public boolean isOccupied() {
        return !getOccupiedBedsSet().isEmpty();
    }
}
