package com.example.msusuarios.controller;

import com.example.msusuarios.dto.ActualizarRequest;
import com.example.msusuarios.dto.LoginRequest;
import com.example.msusuarios.dto.RecuperarRequest;
import com.example.msusuarios.dto.RecuperarResponse;
import com.example.msusuarios.dto.RegistroRequest;
import com.example.msusuarios.dto.RestablecerRequest;
import com.example.msusuarios.dto.UsuarioResponse;
import com.example.msusuarios.service.RecuperacionService;
import com.example.msusuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;
    private final RecuperacionService recuperacion;

    public UsuarioController(UsuarioService servicio, RecuperacionService recuperacion) {
        this.servicio = servicio;
        this.recuperacion = recuperacion;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.registrar(datos));
    }

    @PostMapping("/login")
    public UsuarioResponse iniciarSesion(@Valid @RequestBody LoginRequest datos) {
        return servicio.iniciarSesion(datos);
    }

    // Paso 1 de la recuperación: genera el código de verificación
    @PostMapping("/recuperar")
    public RecuperarResponse solicitarRecuperacion(@Valid @RequestBody RecuperarRequest datos) {
        return recuperacion.solicitar(datos);
    }

    // Paso 2 de la recuperación: valida el código y guarda la clave nueva
    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecerClave(@Valid @RequestBody RestablecerRequest datos) {
        recuperacion.restablecer(datos);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarRequest datos) {
        return servicio.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // Solo para VENTAS: la app envía la cabecera X-Rol con el rol del usuario logueado
    @GetMapping
    public List<UsuarioResponse> listar(
            @RequestHeader(value = "X-Rol", required = false) String rolSolicitante,
            @RequestParam(value = "rol", required = false) String rol) {
        return servicio.listar(rolSolicitante, rol);
    }
}