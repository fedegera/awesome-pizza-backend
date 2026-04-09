package com.awesomepizza.dto;

import com.awesomepizza.model.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        String orderCode,
        OrderStatus status,
        String customerName,
        List<String> pizzas,
        LocalDateTime createdAt
) {}