package com.QuickDrop.QuickDrop.Service;

import com.QuickDrop.QuickDrop.Dtos.OrderRequest;
import com.QuickDrop.QuickDrop.Dtos.OrderResponse;
import com.QuickDrop.QuickDrop.Entity.*;
import com.QuickDrop.QuickDrop.GlobalException.QuickDropException;
import com.QuickDrop.QuickDrop.GlobalException.ResourceNotFoundException;
import com.QuickDrop.QuickDrop.Repository.DeliveryPartnerRepository;
import com.QuickDrop.QuickDrop.Repository.OrderRepository;
import com.QuickDrop.QuickDrop.Repository.UserRepository;
import com.QuickDrop.QuickDrop.WebSocketConfig.OrderStatusUpdate;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DeliveryPartnerRepository deliveryPartnerRepository;
    private final PriceCalculatorService priceCalculatorService;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public OrderResponse createOrder(OrderRequest orderRequest) {
        try {
            User user = userRepository.findById(orderRequest.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", orderRequest.getUserId().toString()));

            Double distance = calculateDistance(orderRequest.getPickupAddress(),
                    orderRequest.getDeliveryAddress());
            Double price = priceCalculatorService.calculatePrice(distance,
                    orderRequest.getPackageDetails().getWeight());

            Order order = new Order();
            order.setOrderId(generateOrderId());
            order.setUser(user);
            order.setPickupAddress(orderRequest.getPickupAddress());
            order.setDeliveryAddress(orderRequest.getDeliveryAddress());
            order.setPackageDetails(orderRequest.getPackageDetails());
            order.setDistance(distance);
            order.setPrice(price);
            order.setInstructions(orderRequest.getInstructions());
            order.setStatus(OrderStatus.PENDING);

            Order savedOrder = orderRepository.save(order);
            log.info("Order created successfully: {}", savedOrder.getOrderId());

            return mapToOrderResponse(savedOrder);

        } catch (Exception e) {
            log.error("Error creating order: ", e);
            throw new QuickDropException("Failed to create order: " + e.getMessage());
        }
    }

    @Override
    public OrderResponse acceptOrder(String orderId, Long deliveryPartnerId) {
        try {
            Order order = orderRepository.findByOrderId(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

            DeliveryPartner deliveryPartner = deliveryPartnerRepository.findById(deliveryPartnerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Delivery partner", deliveryPartnerId.toString()));

            if (order.getStatus() != OrderStatus.PENDING) {
                throw new QuickDropException("Order is not available for acceptance. Current status: " + order.getStatus());
            }

            if (!deliveryPartner.isVerified()) {
                throw new QuickDropException("Delivery partner is not verified");
            }

            order.setDeliveryPartner(deliveryPartner);
            order.setStatus(OrderStatus.ACCEPTED);
            deliveryPartner.setAvailable(false);

            Order updatedOrder = orderRepository.save(order);
            deliveryPartnerRepository.save(deliveryPartner);

            // Notify user about order acceptance
            OrderStatusUpdate statusUpdate = new OrderStatusUpdate(
                    OrderStatus.ACCEPTED,
                    deliveryPartner.getName()
            );

            messagingTemplate.convertAndSend("/topic/order/" + order.getOrderId(), statusUpdate);
            log.info("Order {} accepted by delivery partner {}", orderId, deliveryPartnerId);

            return mapToOrderResponse(updatedOrder);

        } catch (QuickDropException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error accepting order: ", e);
            throw new QuickDropException("Failed to accept order: " + e.getMessage());
        }
    }

    @Override
    public OrderResponse getOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return mapToOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User", userId.toString());
        }

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse updateOrderStatus(String orderId, OrderStatus status) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        order.setStatus(status);

        if (status == OrderStatus.PICKED_UP) {
            order.setPickedUpAt(LocalDateTime.now());
        } else if (status == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
            if (order.getDeliveryPartner() != null) {
                DeliveryPartner partner = order.getDeliveryPartner();
                partner.setAvailable(true);
                deliveryPartnerRepository.save(partner);
            }
        }

        Order updatedOrder = orderRepository.save(order);

        // Notify about status update
        OrderStatusUpdate statusUpdate = new OrderStatusUpdate(status,
                order.getDeliveryPartner() != null ? order.getDeliveryPartner().getName() : null);
        messagingTemplate.convertAndSend("/topic/order/" + orderId, statusUpdate);

        return mapToOrderResponse(updatedOrder);
    }

    @Override
    public void updateDeliveryLocation(String orderId, Location location) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getDeliveryPartner() != null) {
            DeliveryPartner partner = order.getDeliveryPartner();
            partner.setCurrentLocation(location);
            deliveryPartnerRepository.save(partner);

            // Send real-time location update to user
            messagingTemplate.convertAndSend("/topic/tracking/" + orderId, location);
        }
    }

    @Override
    public List<OrderResponse> getAvailableOrders() {
        return orderRepository.findByStatusAndDeliveryPartnerIsNull(OrderStatus.PENDING)
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getDeliveryPartnerOrders(Long deliveryPartnerId) {
        if (!deliveryPartnerRepository.existsById(deliveryPartnerId)) {
            throw new ResourceNotFoundException("Delivery Partner", deliveryPartnerId.toString());
        }

        return orderRepository.findByDeliveryPartnerId(deliveryPartnerId)
                .stream()
                .map(this::mapToOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse cancelOrder(String orderId) {
        Order order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new QuickDropException("Order cannot be cancelled in current status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);

        // If order was accepted by a delivery partner, make them available again
        if (order.getDeliveryPartner() != null) {
            DeliveryPartner partner = order.getDeliveryPartner();
            partner.setAvailable(true);
            deliveryPartnerRepository.save(partner);
        }

        Order cancelledOrder = orderRepository.save(order);

        // Notify about cancellation
        OrderStatusUpdate statusUpdate = new OrderStatusUpdate(OrderStatus.CANCELLED, null);
        messagingTemplate.convertAndSend("/topic/order/" + orderId, statusUpdate);

        return mapToOrderResponse(cancelledOrder);
    }

    private String generateOrderId() {
        return "QD" + System.currentTimeMillis() +
                String.format("%04d", new Random().nextInt(10000));
    }

    // FIXED: Changed RabbitConnectionDetails.Address to Address (your custom class)
    private Double calculateDistance(Address pickup, Address delivery) {
        if (pickup.getLatitude() != null && delivery.getLatitude() != null) {
            return haversineDistance(pickup.getLatitude(), pickup.getLongitude(),
                    delivery.getLatitude(), delivery.getLongitude());
        }
        return 15.0; // Default distance for demo
    }

    private Double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth radius in km

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    private OrderResponse mapToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setOrderId(order.getOrderId());
        response.setStatus(order.getStatus().toString());
        response.setPrice(order.getPrice());
        response.setDistance(order.getDistance());
        response.setCreatedAt(order.getCreatedAt());

        // Add delivery partner info if available
        if (order.getDeliveryPartner() != null) {
            response.setDeliveryPartnerName(order.getDeliveryPartner().getName());
            response.setDeliveryPartnerPhone(order.getDeliveryPartner().getPhone());
        }

        // Add user info
        response.setUserName(order.getUser().getName());
        response.setUserPhone(order.getUser().getPhone());

        // Add formatted addresses
        if (order.getPickupAddress() != null) {
            response.setPickupAddress(order.getPickupAddress().getFormattedAddress());
        }
        if (order.getDeliveryAddress() != null) {
            response.setDeliveryAddress(order.getDeliveryAddress().getFormattedAddress());
        }

        // Calculate estimated delivery time (simple calculation)
        if (order.getStatus() == OrderStatus.ACCEPTED || order.getStatus() == OrderStatus.PICKED_UP) {
            // Assume average speed of 20 km/h in city traffic
            double estimatedHours = order.getDistance() / 20.0;
            LocalDateTime estimatedTime = LocalDateTime.now().plusMinutes((long)(estimatedHours * 60));
            response.setEstimatedDeliveryTime(estimatedTime.format(DateTimeFormatter.ofPattern("hh:mm a")));
        }

        return response;
    }
}