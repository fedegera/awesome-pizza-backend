package com.awesomepizza.controller;

import com.awesomepizza.dto.OrderRequest;
import com.awesomepizza.dto.OrderResponse;
import com.awesomepizza.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Order Controller", description = "API per la gestione del ciclo di vita degli ordini (Clienti e Staff)")
public class OrderController {

    private final OrderService orderService;

    /**
     * Endpoint per i Clienti: Inserimento di un nuovo ordine.
     */
    @Operation(
            summary = "Inserisce un nuovo ordine",
            description = "Consente ai clienti di ordinare una o più pizze. L'ordine viene creato con uno stato iniziale 'PENDING' e un codice univoco."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ordine creato con successo"),
            @ApiResponse(responseCode = "400", description = "Dati di input non validi (es. lista pizze vuota o nome mancante)")
    })
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint per il Pizzaiolo: Segna un ordine specifico come PRONTO.
     */
    @Operation(
            summary = "Segna un ordine come pronto",
            description = "Endpoint dedicato allo staff (pizzaiolo). Cambia lo stato di un ordine specifico in 'READY'. Operazione idempotente."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Stato aggiornato correttamente"),
            @ApiResponse(responseCode = "404", description = "Codice ordine non trovato")
    })
    @PutMapping("/{code}/ready")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsReady(
            @Parameter(description = "Il codice univoco dell'ordine (es. ORD-12345)", example = "ORD-12345")
            @PathVariable String code) {
        orderService.completeOrder(code);
    }

    /**
     * Endpoint per i Clienti: Monitoraggio dello stato dell'ordine tramite codice.
     */
    @Operation(
            summary = "Monitora lo stato di un ordine",
            description = "Recupera i dettagli completi di un ordine, incluso lo stato attuale (PENDING, IN_PROGRESS, READY, etc.), tramite il suo codice univoco."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dettagli ordine recuperati con successo"),
            @ApiResponse(responseCode = "404", description = "Codice ordine non trovato")
    })
    @GetMapping("/{code}")
    public OrderResponse trackOrder(
            @Parameter(description = "Il codice univoco dell'ordine da monitorare", example = "ORD-12345")
            @PathVariable String code) {
        return orderService.getOrderByCode(code);
    }
}