package com.QuickDrop.QuickDrop.Service;

import com.QuickDrop.QuickDrop.Dtos.OrderRequest;
import com.QuickDrop.QuickDrop.Dtos.OrderResponse;
import com.QuickDrop.QuickDrop.Entity.Location;
import com.QuickDrop.QuickDrop.Entity.OrderStatus;

import java.util.List;
public interface OrderService {
    OrderResponse createOrder(OrderRequest orderRequest);
    OrderResponse getOrder(String orderId);
    List<OrderResponse> getUserOrders(Long userId);
    List<OrderResponse> getDeliveryPartnerOrders(Long deliveryPartnerId);
    OrderResponse acceptOrder(String orderId, Long deliveryPartnerId);
    OrderResponse updateOrderStatus(String orderId, OrderStatus status);
    OrderResponse cancelOrder(String orderId);
    void updateDeliveryLocation(String orderId, Location location);
    List<OrderResponse> getAvailableOrders();
}