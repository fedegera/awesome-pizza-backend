package com.awesomepizza.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record OrderRequest(
        @NotBlank(message = "Il nome del cliente è obbligatorio")
        @Size(max = 255, message = "Il nome è troppo lungo (max 255 caratteri)")
        String customerName,

        @NotEmpty(message = "La lista delle pizze non può essere vuota")
        List<String> pizzas
) {}