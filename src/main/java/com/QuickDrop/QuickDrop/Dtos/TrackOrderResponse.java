package com.QuickDrop.QuickDrop.Dtos;

import com.QuickDrop.QuickDrop.Entity.Location;
import lombok.Data;

@Data
public class TrackOrderResponse {
    private String orderId;
    private String status;
    private Location currentLocation;
    private String deliveryPartnerName;
    private String deliveryPartnerPhone;
}