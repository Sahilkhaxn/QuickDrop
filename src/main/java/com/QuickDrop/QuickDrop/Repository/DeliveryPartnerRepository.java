package com.QuickDrop.QuickDrop.Repository;

import com.QuickDrop.QuickDrop.Entity.DeliveryPartner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner, Long> {
    Optional<DeliveryPartner> findByEmail(String email);

    Optional<DeliveryPartner> findByPhone(String phone);

    // Add these methods
    boolean existsByEmail(String email);

    boolean existsByPhone(String phone);

    List<DeliveryPartner> findByIsAvailableTrue();

    List<DeliveryPartner> findByIsAvailableTrueAndVerifiedTrue();
}
