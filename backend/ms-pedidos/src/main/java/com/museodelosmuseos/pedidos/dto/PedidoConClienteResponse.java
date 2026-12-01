package com.museodelosmuseos.pedidos.dto;

import com.museodelosmuseos.pedidos.model.PedidoModel;

/** Un pedido junto con los datos de su cliente, que vienen de ms-usuarios. */
public record PedidoConClienteResponse(
        PedidoModel pedido,
        UsuarioRemoto cliente) {
}
