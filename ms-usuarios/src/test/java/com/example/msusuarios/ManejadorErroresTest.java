package com.example.msusuarios;

import com.example.msusuarios.dto.ErrorRespuesta;
import com.example.msusuarios.exception.ManejadorErrores;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.http.HttpMethod;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ManejadorErroresTest {

    private final ManejadorErrores manejador = new ManejadorErrores();
    private final MockHttpServletRequest peticion = new MockHttpServletRequest("GET", "/api/prueba");

    @Test
    void responseStatusConservaCodigoYMensaje() {
        ResponseEntity<ErrorRespuesta> r = manejador.estadoHttp(
                new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu rol no permite esta acción"), peticion);
        assertEquals(403, r.getStatusCode().value());
        assertEquals(403, r.getBody().estado());
        assertEquals("Forbidden", r.getBody().error());
        assertEquals("Tu rol no permite esta acción", r.getBody().mensaje());
        assertEquals("/api/prueba", r.getBody().ruta());
    }

    @Test
    void responseStatusDe404Y409() {
        assertEquals(404, manejador.estadoHttp(new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe"), peticion)
                .getBody().estado());
        assertEquals(409, manejador.estadoHttp(new ResponseStatusException(HttpStatus.CONFLICT, "Repetido"), peticion)
                .getBody().estado());
    }

    @Test
    void parametroFaltanteEs400() {
        ResponseEntity<ErrorRespuesta> r = manejador.parametroInvalido(
                new MissingServletRequestParameterException("rol", "String"), peticion);
        assertEquals(400, r.getStatusCode().value());
    }

    @Test
    void datoDuplicadoEnBaseDeDatosEs409() {
        ResponseEntity<ErrorRespuesta> r = manejador.datoDuplicado(
                new DataIntegrityViolationException("unique"), peticion);
        assertEquals(409, r.getStatusCode().value());
    }

    @Test
    void rutaInexistenteSigueSiendo404() {
        ResponseEntity<ErrorRespuesta> r = manejador.inesperado(
                new NoResourceFoundException(HttpMethod.GET, "/api/nada", "api/nada"), peticion);
        assertEquals(404, r.getStatusCode().value());
    }

    @Test
    void errorInesperadoEs500SinDetallesInternos() {
        ResponseEntity<ErrorRespuesta> r = manejador.inesperado(new IllegalStateException("NullPointer en linea 42"), peticion);
        assertEquals(500, r.getStatusCode().value());
        assertEquals("Ocurrió un error interno en el servidor", r.getBody().mensaje());
    }
}
