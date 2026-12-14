package com.example.msusuarios;

import com.example.msusuarios.dto.RegistroRequest;
import com.example.msusuarios.dto.UsuarioResponse;
import com.example.msusuarios.model.Rol;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repositorio;

    private UsuarioService servicio;

    @BeforeEach
    void preparar() {
        servicio = new UsuarioService(repositorio);
    }

    @Test
    void registrarSinRolAsignaCliente() {
        when(repositorio.existsByCorreo("ana@mail.com")).thenReturn(false);
        when(repositorio.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        UsuarioResponse r = servicio.registrar(
                new RegistroRequest("Ana", "ana@mail.com", "+56911111111", "Clave123", null));

        assertEquals("CLIENTE", r.rol());
    }

    @Test
    void registrarConRolChefLoGuarda() {
        when(repositorio.existsByCorreo("chef@mail.com")).thenReturn(false);
        when(repositorio.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));

        UsuarioResponse r = servicio.registrar(
                new RegistroRequest("Chef", "chef@mail.com", "+56922222222", "Clave123", "chef"));

        assertEquals("CHEF", r.rol());
    }

    @Test
    void registrarConRolInvalidoResponde400() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () ->
                servicio.registrar(new RegistroRequest("Ana", "ana@mail.com", "+56911111111", "Clave123", "ADMIN")));

        assertEquals(HttpStatus.BAD_REQUEST, e.getStatusCode());
    }

    @Test
    void listarSinSerVentasResponde403() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () ->
                servicio.listar("CLIENTE", null));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
    }

    @Test
    void listarSinCabeceraResponde403() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () ->
                servicio.listar(null, null));

        assertEquals(HttpStatus.FORBIDDEN, e.getStatusCode());
    }

    @Test
    void listarConFiltroUsaElRepositorioPorRol() {
        Usuario chef = new Usuario("Chef", "chef@mail.com", "+56922222222", "hash", Rol.CHEF);
        when(repositorio.findByRol(Rol.CHEF)).thenReturn(List.of(chef));

        List<UsuarioResponse> lista = servicio.listar("VENTAS", "CHEF");

        assertEquals(1, lista.size());
        assertEquals("CHEF", lista.get(0).rol());
        verify(repositorio).findByRol(Rol.CHEF);
    }
}