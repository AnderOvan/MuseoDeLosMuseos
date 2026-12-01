package com.museodelosmuseos.museos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.museodelosmuseos.museos.exception.ConflictoException;
import com.museodelosmuseos.museos.exception.RecursoNoEncontradoException;
import com.museodelosmuseos.museos.model.MuseoModel;
import com.museodelosmuseos.museos.repository.MuseoRepository;

// Pruebas de la capa Service de ms-museos: el repositorio (la base de datos) se simula con Mockito
@ExtendWith(MockitoExtension.class)
class MuseoServiceTest {

    @Mock
    private MuseoRepository repository;

    @InjectMocks
    private MuseoService service;

    private MuseoModel museo(String id, String categoria) {
        return new MuseoModel(id, "Museo de prueba", "Santiago", "Chile", -33.4, -70.6,
                "Descripción", categoria, "Proyecto", "https://museo.cl", 4.5, 10);
    }

    @Test
    void listarConCategoriaFiltraEnElRepositorio() {
        // Given
        when(repository.findByCategoriaIgnoreCase("Arte")).thenReturn(List.of(museo("MU01", "Arte")));
        // When
        List<MuseoModel> resultado = service.listar("Arte");
        // Then
        assertEquals(1, resultado.size());
        verify(repository, never()).findAll();
    }

    @Test
    void obtenerMuseoInexistenteLanza404() {
        when(repository.findById("MU99")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> service.obtener("MU99"));
    }

    @Test
    void crearConIdRepetidoLanzaConflicto() {
        when(repository.existsById("MU01")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> service.crear(museo("MU01", "Arte")));
        verify(repository, never()).save(any());
    }
}
