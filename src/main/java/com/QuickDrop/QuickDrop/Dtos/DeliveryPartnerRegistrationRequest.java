package com.QuickDrop.QuickDrop.Dtos;

import com.QuickDrop.QuickDrop.Entity.Address;
import com.QuickDrop.QuickDrop.Entity.UserAddress;
import com.QuickDrop.QuickDrop.Entity.VehicleType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DeliveryPartnerRegistrationRequest {
    @NotBlank
    private String name;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String phone;

    @NotBlank
    private String password;

    @NotNull
    private VehicleType vehicleType;

    @NotBlank
    private String vehicleNumber;

    @Valid
    private Address address;
}
