package com.example.mscatalogo;

import com.example.mscatalogo.dto.ContenidoRequest;
import com.example.mscatalogo.dto.ContenidoResponse;
import com.example.mscatalogo.model.Contenido;
import com.example.mscatalogo.repository.ContenidoRepository;
import com.example.mscatalogo.service.ContenidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContenidoServiceTest {

    @Mock
    private ContenidoRepository repositorio;

    private ContenidoService servicio;

    private final ContenidoRequest datos =
            new ContenidoRequest("Receta", "Prueba", "Pastelería", "Descripción de prueba", 30, "Básico");

    @BeforeEach
    void preparar() {
        servicio = new ContenidoService(repositorio);
    }

    @Test
    void chefPuedeCrear() {
        when(repositorio.save(any(Contenido.class))).thenAnswer(i -> i.getArgument(0));

        ContenidoResponse r = servicio.crear("CHEF", datos);

        assertEquals("Prueba", r.titulo());
    }

    @Test
    void clientePorRolNoPuedeCrear() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.crear("CLIENTE", datos));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        verify(repositorio, never()).save(any(Contenido.class));
    }

    @Test
    void sinCabeceraNoPuedeCrear() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(null, datos));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
    }

    @Test
    void rolDesconocidoNoPuedeCrear() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.crear("ADMIN", datos));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
    }

    @Test
    void ventasNoPuedeEditar() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar("VENTAS", 1L, datos));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
    }

    @Test
    void chefPuedeEditar() {
        Contenido existente = new Contenido("Receta", "Antiguo", "Pastelería", "Texto", 10, "Básico");
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(any(Contenido.class))).thenAnswer(i -> i.getArgument(0));

        ContenidoResponse r = servicio.actualizar("chef", 1L, datos);

        assertEquals("Prueba", r.titulo());
    }

    @Test
    void chefNoPuedeEliminar() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.eliminar("CHEF", 1L));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
        verify(repositorio, never()).deleteById(any());
    }

    @Test
    void marketingPuedeEliminar() {
        when(repositorio.existsById(1L)).thenReturn(true);

        servicio.eliminar("MARKETING", 1L);

        verify(repositorio).deleteById(1L);
    }

    @Test
    void marketingEliminarInexistenteResponde404() {
        when(repositorio.existsById(99L)).thenReturn(false);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.eliminar("MARKETING", 99L));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }
}