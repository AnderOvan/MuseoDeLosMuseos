package com.museodelosmuseos.pedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.museodelosmuseos.pedidos.dto.PedidoConClienteResponse;
import com.museodelosmuseos.pedidos.dto.UsuarioRemoto;
import com.museodelosmuseos.pedidos.exception.ServicioNoDisponibleException;
import com.museodelosmuseos.pedidos.model.EstadoPedido;
import com.museodelosmuseos.pedidos.model.PedidoModel;
import com.museodelosmuseos.pedidos.repository.PedidoRepository;

// Pruebas de ms-pedidos: el repositorio y la llamada a ms-usuarios (Feign) se simulan con Mockito
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository repository;

    @Mock
    private UsuarioRemotoService usuarios;

    @InjectMocks
    private PedidoService service;

    private PedidoModel pedido(Long id, Long usuarioId) {
        PedidoModel p = new PedidoModel();
        p.setId(id);
        p.setUsuarioId(usuarioId);
        p.setClienteNombre("Cliente");
        p.setResumen("1x Libro");
        p.setTotal(39.0);
        p.setDestino("Chile");
        p.setTipoEnvio("Estándar");
        return p;
    }

    @Test
    void crearPedidoNacePendienteYConNumeroMDM() {
        // Given: la base asigna el id 7
        when(repository.save(any())).thenAnswer(inv -> {
            PedidoModel p = inv.getArgument(0);
            if (p.getId() == null) p.setId(7L);
            return p;
        });
        // When
        PedidoModel creado = service.crear(pedido(null, 5L));
        // Then
        assertEquals(EstadoPedido.PENDIENTE, creado.getEstado());
        assertEquals("MDM-00007", creado.getNumero());
    }

    @Test
    void pedidoConClienteJuntaDatosDeMsUsuarios() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 5L)));
        when(usuarios.obtener(5L)).thenReturn(new UsuarioRemoto(5L, "Ana", "ana@mail.cl", "CLIENTE"));

        PedidoConClienteResponse respuesta = service.obtenerConCliente(1L);

        assertEquals("Ana", respuesta.cliente().nombre());
        assertEquals(1L, respuesta.pedido().getId());
    }

    @Test
    void siMsUsuariosEstaCaidoSeResponde503() {
        when(repository.findById(1L)).thenReturn(Optional.of(pedido(1L, 5L)));
        when(usuarios.obtener(5L)).thenThrow(new ServicioNoDisponibleException("El servicio de usuarios no está disponible"));

        assertThrows(ServicioNoDisponibleException.class, () -> service.obtenerConCliente(1L));
    }
}
