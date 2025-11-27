package com.QuickDrop.QuickDrop.Dtos;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class OrderResponse {
    private String orderId;
    private String status;
    private Double price;
    private Double distance;
    private String estimatedDeliveryTime;
    private LocalDateTime createdAt;
    private String userName;
    private String userPhone;
    private String deliveryPartnerName;
    private String deliveryPartnerPhone;
    private String pickupAddress;
    private String deliveryAddress;
}