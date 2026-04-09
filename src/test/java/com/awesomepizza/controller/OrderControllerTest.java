package com.awesomepizza.controller;

import com.awesomepizza.exception.OrderNotFoundException;
import com.awesomepizza.service.OrderService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired private MockMvc mockMvc;

    @MockitoBean private OrderService orderService;

    @Test
    @DisplayName("GET /orders/{code} - 404 con OrderNotFoundException")
    void trackOrder_notFound() throws Exception {
        when(orderService.getOrderByCode("FAKE")).thenThrow(new OrderNotFoundException("Messaggio custom"));

        mockMvc.perform(get("/api/v1/orders/FAKE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Messaggio custom"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("PUT /orders/{code}/ready - 204 Successo")
    void markAsReady_success() throws Exception {
        doNothing().when(orderService).completeOrder("ORD-123");

        mockMvc.perform(put("/api/v1/orders/ORD-123/ready"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("PUT /orders/{code}/ready - 404 se l'ordine non esiste")
    void markAsReady_notFound() throws Exception {
        doThrow(new OrderNotFoundException("Ordine non trovato"))
                .when(orderService).completeOrder("NON-ESISTE");

        mockMvc.perform(put("/api/v1/orders/NON-ESISTE/ready"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ordine non trovato"));
    }

    @Test
    @DisplayName("POST /orders - Deve restituire 400 se i dati sono invalidi")
    void createOrder_shouldReturn400_whenValidationFails() throws Exception {
        // Caso 1: Customer name vuoto
        String invalidJson = "{\"customerName\": \"\", \"pizzas\": [\"Margherita\"]}";

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        // Caso 2: Lista pizze vuota
        String emptyPizzasJson = "{\"customerName\": \"Leonardo\", \"pizzas\": []}";

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(emptyPizzasJson))
                .andExpect(status().isBadRequest());

        // Assert: Il service non deve essere mai stato chiamato
        verifyNoInteractions(orderService);
    }

    @Test
    @DisplayName("POST /orders - 400 se il nome supera i 255 caratteri")
    void createOrder_nameTooLong() throws Exception {
        String longName = "A".repeat(256); // Stringa di 256 caratteri
        String json = String.format("{\"customerName\": \"%s\", \"pizzas\": [\"Margherita\"]}", longName);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}