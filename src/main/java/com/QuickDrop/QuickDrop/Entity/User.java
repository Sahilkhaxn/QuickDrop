package com.QuickDrop.QuickDrop.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@AttributeOverrides({
        @AttributeOverride(name = "address.street", column = @Column(name = "user_street")),
        @AttributeOverride(name = "address.city", column = @Column(name = "user_city")),
        @AttributeOverride(name = "address.state", column = @Column(name = "user_state")),
        @AttributeOverride(name = "address.pincode", column = @Column(name = "user_pincode")),
        @AttributeOverride(name = "address.landmark", column = @Column(name = "user_landmark")),
        @AttributeOverride(name = "address.latitude", column = @Column(name = "user_latitude")),
        @AttributeOverride(name = "address.longitude", column = @Column(name = "user_longitude"))
})
public class User {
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
    private UserRole role;

    @Embedded
    private Address address; // This is the only address field

    private boolean enabled = true;

    @CreationTimestamp
    private LocalDateTime createdAt;
}