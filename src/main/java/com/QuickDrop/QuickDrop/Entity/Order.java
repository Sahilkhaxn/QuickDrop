package com.QuickDrop.QuickDrop.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@AttributeOverrides({
        @AttributeOverride(name = "pickupAddress.street", column = @Column(name = "pickup_street")),
        @AttributeOverride(name = "pickupAddress.city", column = @Column(name = "pickup_city")),
        @AttributeOverride(name = "pickupAddress.state", column = @Column(name = "pickup_state")),
        @AttributeOverride(name = "pickupAddress.pincode", column = @Column(name = "pickup_pincode")),
        @AttributeOverride(name = "pickupAddress.landmark", column = @Column(name = "pickup_landmark")),
        @AttributeOverride(name = "pickupAddress.latitude", column = @Column(name = "pickup_latitude")),
        @AttributeOverride(name = "pickupAddress.longitude", column = @Column(name = "pickup_longitude")),

        @AttributeOverride(name = "deliveryAddress.street", column = @Column(name = "delivery_street")),
        @AttributeOverride(name = "deliveryAddress.city", column = @Column(name = "delivery_city")),
        @AttributeOverride(name = "deliveryAddress.state", column = @Column(name = "delivery_state")),
        @AttributeOverride(name = "deliveryAddress.pincode", column = @Column(name = "delivery_pincode")),
        @AttributeOverride(name = "deliveryAddress.landmark", column = @Column(name = "delivery_landmark")),
        @AttributeOverride(name = "deliveryAddress.latitude", column = @Column(name = "delivery_latitude")),
        @AttributeOverride(name = "deliveryAddress.longitude", column = @Column(name = "delivery_longitude"))
})
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String orderId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "delivery_partner_id")
    private DeliveryPartner deliveryPartner;

    @Embedded
    private Address pickupAddress;

    @Embedded
    private Address deliveryAddress;

    @Embedded
    private PackageDetails packageDetails;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    private Double price;

    private Double distance; // in km

    private String instructions;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime pickedUpAt;

    private LocalDateTime deliveredAt;
}