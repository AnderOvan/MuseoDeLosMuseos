package com.museodelosmuseos.usuarios.dto;

import com.museodelosmuseos.usuarios.model.Rol;

public record UsuarioResponse(
        Long id,
        String nombre,
        String rut,
        String correo,
        String despacho,
        Rol rol,
        int avatar,
        long fechaRegistro) {
}


