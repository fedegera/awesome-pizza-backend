package com.awesomepizza.service;

import com.awesomepizza.dto.OrderCreatedEvent;
import com.awesomepizza.dto.OrderRequest;
import com.awesomepizza.dto.OrderResponse;
import com.awesomepizza.exception.OrderNotFoundException;
import com.awesomepizza.model.OrderStatus;
import com.awesomepizza.model.PizzaOrder;
import com.awesomepizza.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public OrderResponse createOrder(OrderRequest request) {
        PizzaOrder order = new PizzaOrder();
        order.setCustomerName(request.customerName());
        order.setPizzaNames(request.pizzas());
        order.setOrderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        PizzaOrder savedOrder = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderCreatedEvent(
                savedOrder.getId(),
                savedOrder.getOrderCode(),
                savedOrder.getCustomerName()
        ));

        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(PizzaOrder order) {
        return new OrderResponse(
                order.getOrderCode(),
                order.getStatus(),
                order.getCustomerName(),
                order.getPizzaNames(),
                order.getCreatedAt()
        );
    }

    @Transactional
    public void updateStatus(UUID orderId, OrderStatus newStatus) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(newStatus);
            orderRepository.saveAndFlush(order);
        });
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByCode(String orderCode) {
        PizzaOrder order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new OrderNotFoundException("Ordine non trovato"));

        return mapToResponse(order);
    }

    @Transactional
    public void completeOrder(String orderCode) {
        PizzaOrder order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new OrderNotFoundException("Ordine non trovato"));

        this.updateStatus(order.getId(), OrderStatus.READY);
    }
}