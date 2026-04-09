package com.awesomepizza.dto;

import java.util.UUID;

public record OrderCreatedEvent(
        UUID orderId,
        String orderCode,
        String customerName
) {}