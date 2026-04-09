package com.awesomepizza.service;

import com.awesomepizza.dto.OrderCreatedEvent;
import com.awesomepizza.dto.OrderRequest;
import com.awesomepizza.dto.OrderResponse;
import com.awesomepizza.exception.OrderNotFoundException;
import com.awesomepizza.model.OrderStatus;
import com.awesomepizza.model.PizzaOrder;
import com.awesomepizza.repository.OrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("Deve creare un ordine e pubblicare l'evento interno di Spring")
    void createOrder_success() {
        // Arrange
        OrderRequest request = new OrderRequest("Camilla", List.of("Margherita"));

        when(orderRepository.save(any(PizzaOrder.class))).thenAnswer(i -> {
            PizzaOrder o = i.getArgument(0);
            o.setId(UUID.randomUUID());
            return o;
        });

        // Act
        OrderResponse response = orderService.createOrder(request);

        // Assert
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.customerName()).isEqualTo("Camilla");

        // Verifica che l'evento sia stato pubblicato internamente a Spring
        verify(eventPublisher).publishEvent(any(OrderCreatedEvent.class));
    }

    @Test
    @DisplayName("updateStatus deve persistere il cambio stato con saveAndFlush")
    void updateStatus_success() {
        // Arrange
        UUID id = UUID.randomUUID();
        PizzaOrder order = new PizzaOrder();
        order.setId(id);
        when(orderRepository.findById(id)).thenReturn(Optional.of(order));

        // Act
        orderService.updateStatus(id, OrderStatus.IN_PROGRESS);

        // Assert
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        verify(orderRepository).saveAndFlush(order);
    }

    @Test
    @DisplayName("Deve lanciare OrderNotFoundException se il codice è errato")
    void getOrderByCode_notFound() {
        // Arrange
        String invalidCode = "INVALID";
        when(orderRepository.findByOrderCode(invalidCode)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(OrderNotFoundException.class, () -> orderService.getOrderByCode(invalidCode));
    }

    @Test
    @DisplayName("completeOrder deve lanciare OrderNotFoundException se il codice è inesistente")
    void completeOrder_notFound() {
        String code = "FAKE-CODE";
        when(orderRepository.findByOrderCode(code)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class, () -> orderService.completeOrder(code));

        // Verifichiamo che non provi nemmeno ad aggiornare lo stato
        verify(orderRepository, never()).saveAndFlush(any());
    }
}