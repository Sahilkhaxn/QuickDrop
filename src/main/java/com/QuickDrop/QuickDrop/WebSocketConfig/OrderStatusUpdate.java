package com.QuickDrop.QuickDrop.WebSocketConfig;

import com.QuickDrop.QuickDrop.Entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusUpdate {
    private OrderStatus status;
    private String message;
    private String deliveryPartnerName;
    private LocalDateTime timestamp;

    public OrderStatusUpdate(OrderStatus status, String deliveryPartnerName) {
        this.status = status;
        this.deliveryPartnerName = deliveryPartnerName;
        this.timestamp = LocalDateTime.now();
        this.message = "Order " + status.toString().toLowerCase().replace("_", " ");
    }
}