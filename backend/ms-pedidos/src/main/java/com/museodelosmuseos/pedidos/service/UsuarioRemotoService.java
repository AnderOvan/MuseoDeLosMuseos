package com.museodelosmuseos.pedidos.service;

import org.springframework.stereotype.Service;

import com.museodelosmuseos.pedidos.client.UsuarioClient;
import com.museodelosmuseos.pedidos.dto.UsuarioRemoto;
import com.museodelosmuseos.pedidos.exception.RecursoNoEncontradoException;
import com.museodelosmuseos.pedidos.exception.ServicioNoDisponibleException;

import feign.FeignException;

/**
 * Comunicación con ms-usuarios a través de OpenFeign.
 * Traduce los errores de la llamada remota a errores propios de ms-pedidos:
 *  - 404 de ms-usuarios      -> RecursoNoEncontradoException (404)
 *  - ms-usuarios no responde -> ServicioNoDisponibleException (503)
 */
@Service
public class UsuarioRemotoService {

    private final UsuarioClient client;

    public UsuarioRemotoService(UsuarioClient client) {
        this.client = client;
    }

    public UsuarioRemoto obtener(Long usuarioId) {
        try {
            return client.obtenerUsuario(usuarioId);
        } catch (FeignException.NotFound e) {
            throw new RecursoNoEncontradoException("Usuario " + usuarioId + " no encontrado");
        } catch (FeignException e) {
            throw new ServicioNoDisponibleException("El servicio de usuarios no está disponible");
        }
    }

    public void verificarExiste(Long usuarioId) {
        obtener(usuarioId);
    }
}
