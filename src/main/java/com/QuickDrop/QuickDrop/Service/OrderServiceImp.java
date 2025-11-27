package com.QuickDrop.QuickDrop.Service;

import com.QuickDrop.QuickDrop.Dtos.OrderRequest;
import com.QuickDrop.QuickDrop.Dtos.OrderResponse;
import com.QuickDrop.QuickDrop.Entity.Location;
import com.QuickDrop.QuickDrop.Entity.OrderStatus;

import java.util.List;

// Order Service Interface
public interface OrderServiceImp {
    OrderResponse createOrder(OrderRequest orderRequest);
    OrderResponse getOrder(String orderId);
    List<OrderResponse> getUserOrders(Long userId);
    OrderResponse acceptOrder(Long orderId, Long deliveryPartnerId);
    OrderResponse updateOrderStatus(String orderId, OrderStatus status);
    void updateDeliveryLocation(String orderId, Location location);
    List<OrderResponse> getAvailableOrders();
}
