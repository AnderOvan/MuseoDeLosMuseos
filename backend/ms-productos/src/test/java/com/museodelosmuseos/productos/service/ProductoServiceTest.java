package com.museodelosmuseos.productos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.museodelosmuseos.productos.exception.ConflictoException;
import com.museodelosmuseos.productos.exception.RecursoNoEncontradoException;
import com.museodelosmuseos.productos.model.ProductoModel;
import com.museodelosmuseos.productos.repository.ProductoRepository;

// Pruebas de la capa Service de ms-productos con el repositorio simulado (Mockito)
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    private ProductoModel producto(String id) {
        return new ProductoModel(id, "Libro de prueba", "Descripción", 35.0, null, "Libro", 10);
    }

    @Test
    void crearConIdRepetidoLanzaConflicto() {
        when(repository.existsById("L001")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> service.crear(producto("L001")));
        verify(repository, never()).save(any());
    }

    @Test
    void actualizarUsaElIdDeLaUrl() {
        // Given: el producto existe y el JSON trae otro id
        when(repository.findById("L001")).thenReturn(Optional.of(producto("L001")));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        // When
        ProductoModel actualizado = service.actualizar("L001", producto("OTRO"));
        // Then: manda el id de la URL
        assertEquals("L001", actualizado.getId());
    }

    @Test
    void eliminarProductoInexistenteLanza404() {
        when(repository.findById("X999")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar("X999"));
    }
}
