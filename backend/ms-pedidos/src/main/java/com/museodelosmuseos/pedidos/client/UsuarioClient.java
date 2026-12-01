package com.museodelosmuseos.pedidos.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.museodelosmuseos.pedidos.dto.UsuarioRemoto;

/**
 * Cliente OpenFeign hacia ms-usuarios.
 * "ms-usuarios" es el nombre con que ese microservicio se registra en Eureka,
 * así que no hace falta escribir su puerto: Eureka entrega la dirección.
 */
@FeignClient(name = "ms-usuarios")
public interface UsuarioClient {

    // GET http://ms-usuarios/api/usuarios/{id}
    @GetMapping("/api/usuarios/{id}")
    UsuarioRemoto obtenerUsuario(@PathVariable("id") Long id);
}
