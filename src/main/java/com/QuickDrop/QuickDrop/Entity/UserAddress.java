package com.QuickDrop.QuickDrop.Entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress {
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String landmark;
    // For coordinates
    private Double latitude;
    private Double longitude;
}

