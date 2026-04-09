package com.awesomepizza;

import com.awesomepizza.consumer.OrderConsumer;
import com.awesomepizza.dto.OrderCreatedEvent;
import com.awesomepizza.dto.OrderResponse;
import com.awesomepizza.model.OrderStatus;
import com.awesomepizza.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderConsumerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderConsumer orderConsumer;

    @Test
    @DisplayName("Il Consumer deve processare l'ordine se lo stato è PENDING")
    void receiveOrder_sequence_success() {
        // Arrange
        UUID id = UUID.randomUUID();
        String code = "ORD-123";
        OrderCreatedEvent event = new OrderCreatedEvent(id, code, "Camilla");

        OrderResponse mockResponse = new OrderResponse(code, OrderStatus.PENDING, "Camilla", null, null);
        when(orderService.getOrderByCode(code)).thenReturn(mockResponse);

        // Act
        orderConsumer.receiveOrder(event);

        // Assert
        InOrder inOrder = inOrder(orderService);
        inOrder.verify(orderService).updateStatus(id, OrderStatus.IN_PROGRESS);
        inOrder.verify(orderService).updateStatus(id, OrderStatus.READY);
    }

    @Test
    @DisplayName("Il Consumer deve ignorare l'ordine se è già stato processato (Idempotenza)")
    void receiveOrder_idempotency_skip() {
        // Arrange
        UUID id = UUID.randomUUID();
        String code = "ORD-123";
        OrderCreatedEvent event = new OrderCreatedEvent(id, code, "Camilla");

        OrderResponse mockResponse = new OrderResponse(code, OrderStatus.IN_PROGRESS, "Camilla", null, null);
        when(orderService.getOrderByCode(code)).thenReturn(mockResponse);

        // Act
        orderConsumer.receiveOrder(event);

        // Assert
        verify(orderService, never()).updateStatus(any(), any());
    }
}
