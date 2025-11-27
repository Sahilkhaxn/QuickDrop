package com.QuickDrop.QuickDrop.Dtos;

import com.QuickDrop.QuickDrop.Entity.Address;
import com.QuickDrop.QuickDrop.Entity.UserAddress;
import com.QuickDrop.QuickDrop.Entity.PackageDetails;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotNull
    private Long userId;

    @Valid
    private Address pickupAddress;

    @Valid
    private Address deliveryAddress;

    @Valid
    private PackageDetails packageDetails;

    private String instructions;
}