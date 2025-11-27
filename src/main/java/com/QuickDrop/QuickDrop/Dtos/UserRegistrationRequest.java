package com.QuickDrop.QuickDrop.Dtos;

import com.QuickDrop.QuickDrop.Entity.Address;
import com.QuickDrop.QuickDrop.Entity.UserAddress;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRegistrationRequest {

        @NotBlank
        private String name;

        @Email
        @NotBlank
        private String email;

        @NotBlank
        private String phone;

        @NotBlank
        private String password;

        @Valid
        private Address address; // Changed from userAddress to address
    }





