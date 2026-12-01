package com.museodelosmuseos.pedidos.dto;

import com.museodelosmuseos.pedidos.model.EstadoPedido;

import jakarta.validation.constraints.NotNull;

public record EstadoPedidoRequest(
        @NotNull(message = "El estado es obligatorio") EstadoPedido estado) {
}


