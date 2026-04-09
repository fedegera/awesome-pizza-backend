package com.awesomepizza.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter @Setter
public class PizzaOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String orderCode;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(name = "customer_name", nullable = false, length = 255)
    private String customerName;

    @ElementCollection
    @CollectionTable(name = "order_pizzas", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "pizza_name")
    private List<String> pizzaNames;

    private LocalDateTime createdAt = LocalDateTime.now();

    @Version
    private Long version;
}