package com.QuickDrop.QuickDrop.Repository;

import com.QuickDrop.QuickDrop.Entity.Order;
import com.QuickDrop.QuickDrop.Entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    Optional<Order> findByOrderId(String orderId);
    List<Order> findByUserId(Long userId);
    List<Order> findByDeliveryPartnerId(Long deliveryPartnerId);
    List<Order> findByStatusAndDeliveryPartnerIsNull(OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.deliveryPartner.id = :partnerId AND o.status IN :statuses")
    List<Order> findActiveOrdersByPartner(@Param("partnerId") Long partnerId,
                                          @Param("statuses") List<OrderStatus> statuses);
}

