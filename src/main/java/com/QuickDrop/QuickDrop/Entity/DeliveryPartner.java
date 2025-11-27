package com.QuickDrop.QuickDrop.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_partners")
@Data
@NoArgsConstructor
@AllArgsConstructor
@AttributeOverrides({
        @AttributeOverride(name = "address.street", column = @Column(name = "address_street")),
        @AttributeOverride(name = "address.city", column = @Column(name = "address_city")),
        @AttributeOverride(name = "address.state", column = @Column(name = "address_state")),
        @AttributeOverride(name = "address.pincode", column = @Column(name = "address_pincode")),
        @AttributeOverride(name = "address.landmark", column = @Column(name = "address_landmark")),
        @AttributeOverride(name = "address.latitude", column = @Column(name = "address_latitude")),
        @AttributeOverride(name = "address.longitude", column = @Column(name = "address_longitude")),

        @AttributeOverride(name = "currentLocation.latitude", column = @Column(name = "current_latitude")),
        @AttributeOverride(name = "currentLocation.longitude", column = @Column(name = "current_longitude")),
        @AttributeOverride(name = "currentLocation.lastUpdated", column = @Column(name = "location_last_updated"))
})
public class DeliveryPartner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true, nullable = false)
    private String phone;

    private String password;

    @Enumerated(EnumType.STRING)
    private VehicleType vehicleType;

    private String vehicleNumber;

    @Embedded
    private Address address;

    private boolean isAvailable = false;

    @Embedded
    private Location currentLocation;

    private Double rating = 5.0;

    private boolean verified = false;

    @CreationTimestamp
    private LocalDateTime createdAt;
}