package com.QuickDrop.QuickDrop.Controller;

import com.QuickDrop.QuickDrop.Dtos.ApiResponse;
import com.QuickDrop.QuickDrop.Dtos.LocationUpdateRequest;
import com.QuickDrop.QuickDrop.Dtos.OrderRequest;
import com.QuickDrop.QuickDrop.Dtos.OrderResponse;
import com.QuickDrop.QuickDrop.Entity.Location;
import com.QuickDrop.QuickDrop.Entity.OrderStatus;
import com.QuickDrop.QuickDrop.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

// Order Controller
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        OrderResponse order = orderService.createOrder(orderRequest);
        return ResponseEntity.ok(ApiResponse.success(order, "Order created successfully"));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable String orderId) {
        OrderResponse order = orderService.getOrder(orderId);
        return ResponseEntity.ok(ApiResponse.success(order, "Order retrieved successfully"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getUserOrders(@PathVariable Long userId) {
        List<OrderResponse> orders = orderService.getUserOrders(userId);
        return ResponseEntity.ok(ApiResponse.success(orders, "Orders retrieved successfully"));
    }

    @PutMapping("/{orderId}/accept/{deliveryPartnerId}")
    public ResponseEntity<ApiResponse<OrderResponse>> acceptOrder(
            @PathVariable Long orderId,
            @PathVariable Long deliveryPartnerId) {
        OrderResponse order = orderService.acceptOrder(String.valueOf(orderId), deliveryPartnerId);
        return ResponseEntity.ok(ApiResponse.success(order, "Order accepted successfully"));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable String orderId,
            @RequestParam OrderStatus status) {
        OrderResponse order = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(ApiResponse.success(order, "Order status updated"));
    }

    @PostMapping("/{orderId}/location")
    public ResponseEntity<ApiResponse<Void>> updateLocation(
            @PathVariable String orderId,
            @Valid @RequestBody LocationUpdateRequest locationRequest) {
        Location location = new Location(locationRequest.getLatitude(),
                locationRequest.getLongitude(), LocalDateTime.now());
        orderService.updateDeliveryLocation(orderId, location);
        return ResponseEntity.ok(ApiResponse.success(null, "Location updated"));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAvailableOrders() {
        List<OrderResponse> orders = orderService.getAvailableOrders();
        return ResponseEntity.ok(ApiResponse.success(orders, "Available orders retrieved"));
    }
}
