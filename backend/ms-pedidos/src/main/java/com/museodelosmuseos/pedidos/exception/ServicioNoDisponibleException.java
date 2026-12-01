package com.museodelosmuseos.pedidos.exception;

/** Otro microservicio (por ejemplo ms-usuarios) está apagado o no responde: error 503. */
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
