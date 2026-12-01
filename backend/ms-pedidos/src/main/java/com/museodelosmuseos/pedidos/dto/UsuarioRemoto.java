package com.museodelosmuseos.pedidos.dto;

/**
 * Datos del usuario que responde ms-usuarios (solo los que necesita ms-pedidos).
 * Los demás campos del JSON se ignoran.
 */
public record UsuarioRemoto(
        Long id,
        String nombre,
        String correo,
        String rol) {
}
