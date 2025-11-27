package com.QuickDrop.QuickDrop.Entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PackageDetails {
    private String itemType;
    private String description;
    private Double weight; // in kg
    private String dimensions; // LxBxH format
}
