package com.awesomepizza.consumer;

import com.awesomepizza.config.RabbitMQConfig;
import com.awesomepizza.dto.OrderCreatedEvent;
import com.awesomepizza.dto.OrderResponse;
import com.awesomepizza.model.OrderStatus;
import com.awesomepizza.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderConsumer {

    private final OrderService orderService;
    private static final long COOKING_TIME = 30000; //30 secondi

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveOrder(OrderCreatedEvent event) {
        log.info("CUCINA: Ricevuto ordine {}", event.orderCode());

        OrderResponse currentOrder = orderService.getOrderByCode(event.orderCode());

        if (currentOrder.status() != OrderStatus.PENDING) {
            log.warn("CUCINA: Ordine {} già in lavorazione o pronto. Salto il processo.", event.orderCode());
            return;
        }

        // PASSAGGIO 1: In lavorazione
        orderService.updateStatus(event.orderId(), OrderStatus.IN_PROGRESS);
        log.info("CUCINA: Stato aggiornato a IN_PROGRESS");

        // PASSAGGIO 2: Cottura (30 secondi)
        try {
            Thread.sleep(COOKING_TIME);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // PASSAGGIO 3: Pronto
        orderService.updateStatus(event.orderId(), OrderStatus.READY);
        log.info("CUCINA: Stato aggiornato a READY");
    }
}