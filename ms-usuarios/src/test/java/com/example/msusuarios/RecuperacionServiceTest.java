package com.example.msusuarios;

import com.example.msusuarios.dto.RecuperarRequest;
import com.example.msusuarios.dto.RecuperarResponse;
import com.example.msusuarios.dto.RestablecerRequest;
import com.example.msusuarios.model.Rol;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.service.RecuperacionService;
import com.example.msusuarios.util.Seguridad;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecuperacionServiceTest {

    // Reloj que se puede adelantar para probar el vencimiento del código
    private static class RelojMutable extends Clock {
        Instant ahora = Instant.parse("2026-12-12T12:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }
    }

    private static final String CORREO = "ana@mail.com";

    @Mock
    private UsuarioRepository repositorio;

    private RelojMutable reloj;
    private RecuperacionService servicio;
    private Usuario usuario;

    @BeforeEach
    void preparar() {
        reloj = new RelojMutable();
        servicio = new RecuperacionService(repositorio, reloj);
        usuario = new Usuario("Ana", CORREO, "+56911111111", Seguridad.sha256("ClaveVieja1"), Rol.CLIENTE);
    }

    @Test
    void solicitarConCorreoInexistenteResponde404() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(false);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.solicitar(new RecuperarRequest(CORREO)));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }

    @Test
    void solicitarGeneraCodigoDeSeisDigitos() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(true);

        RecuperarResponse r = servicio.solicitar(new RecuperarRequest(CORREO));

        assertTrue(r.codigoDemo().matches("\\d{6}"));
    }

    @Test
    void restablecerConCodigoCorrectoCambiaLaClave() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(true);
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        String codigo = servicio.solicitar(new RecuperarRequest(CORREO)).codigoDemo();

        servicio.restablecer(new RestablecerRequest(CORREO, codigo, "ClaveNueva1"));

        assertEquals(Seguridad.sha256("ClaveNueva1"), usuario.getClaveHash());
        verify(repositorio).save(usuario);
    }

    @Test
    void restablecerConCodigoIncorrectoResponde400() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(true);
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        servicio.solicitar(new RecuperarRequest(CORREO));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.restablecer(new RestablecerRequest(CORREO, "abc", "ClaveNueva1")));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
        assertNotEquals(Seguridad.sha256("ClaveNueva1"), usuario.getClaveHash());
        verify(repositorio, never()).save(any(Usuario.class));
    }

    @Test
    void restablecerConCodigoVencidoResponde400() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(true);
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        String codigo = servicio.solicitar(new RecuperarRequest(CORREO)).codigoDemo();
        reloj.ahora = reloj.ahora.plusSeconds(11 * 60);

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.restablecer(new RestablecerRequest(CORREO, codigo, "ClaveNueva1")));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }

    @Test
    void elCodigoSoloSirveUnaVez() {
        when(repositorio.existsByCorreo(CORREO)).thenReturn(true);
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        String codigo = servicio.solicitar(new RecuperarRequest(CORREO)).codigoDemo();
        servicio.restablecer(new RestablecerRequest(CORREO, codigo, "ClaveNueva1"));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.restablecer(new RestablecerRequest(CORREO, codigo, "OtraClave22")));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }

    @Test
    void restablecerSinHaberSolicitadoCodigoResponde400() {
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.restablecer(new RestablecerRequest(CORREO, "123456", "ClaveNueva1")));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }

    @Test
    void restablecerConCorreoInexistenteResponde404() {
        when(repositorio.findByCorreo(CORREO)).thenReturn(Optional.empty());

        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> servicio.restablecer(new RestablecerRequest(CORREO, "123456", "ClaveNueva1")));

        assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
    }
}