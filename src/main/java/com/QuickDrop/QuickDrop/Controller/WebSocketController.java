package com.QuickDrop.QuickDrop.Controller;

import com.QuickDrop.QuickDrop.Entity.Location;
import com.QuickDrop.QuickDrop.WebSocketConfig.OrderStatusUpdate;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class WebSocketController {

    @MessageMapping("/order.updateLocation")
    @SendTo("/topic/tracking/{orderId}")
    public Location updateLocation(@DestinationVariable String orderId, Location location) {
        return location;
    }

    @MessageMapping("/order.statusUpdate")
    @SendTo("/topic/order/{orderId}")
    public OrderStatusUpdate updateStatus(@DestinationVariable String orderId, OrderStatusUpdate update) {
        return update;
    }
}
