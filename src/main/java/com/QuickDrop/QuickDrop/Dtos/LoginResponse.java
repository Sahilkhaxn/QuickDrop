package com.QuickDrop.QuickDrop.Dtos;

import com.QuickDrop.QuickDrop.Entity.UserRole;
import lombok.Data;

@Data
public class LoginResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private UserRole role;
    private Long userId;
    private String name;
    private String email;

    public LoginResponse(String accessToken, UserRole role, Long userId, String name, String email) {
        this.accessToken = accessToken;
        this.role = role;
        this.userId = userId;
        this.name = name;
        this.email = email;
    }
}
