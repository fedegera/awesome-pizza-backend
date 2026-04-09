package com.awesomepizza.repository;

import com.awesomepizza.model.PizzaOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<PizzaOrder, UUID> {
    Optional<PizzaOrder> findByOrderCode(String orderCode);
}