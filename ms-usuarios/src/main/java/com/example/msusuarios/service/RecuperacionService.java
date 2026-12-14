package com.example.msusuarios.service;

import com.example.msusuarios.dto.RecuperarRequest;
import com.example.msusuarios.dto.RecuperarResponse;
import com.example.msusuarios.dto.RestablecerRequest;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.util.Seguridad;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RecuperacionService {

    private static final Duration VIGENCIA = Duration.ofMinutes(10);

    private final UsuarioRepository repositorio;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();

    // Códigos vigentes por correo. Viven en memoria: si el servicio se reinicia se pierden.
    private final Map<String, Codigo> codigos = new ConcurrentHashMap<>();

    @Autowired
    public RecuperacionService(UsuarioRepository repositorio) {
        this(repositorio, Clock.systemDefaultZone());
    }

    // El reloj se puede reemplazar para probar el vencimiento del código
    public RecuperacionService(UsuarioRepository repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    // 404 si el correo no está registrado
    public RecuperarResponse solicitar(RecuperarRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        if (!repositorio.existsByCorreo(correo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo");
        }
        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        codigos.put(correo, new Codigo(codigo, reloj.instant().plus(VIGENCIA)));
        return new RecuperarResponse("Código generado. Vence en 10 minutos.", codigo);
    }

    // 404 si el correo no existe; 400 si el código es incorrecto, vencido o ya se usó
    public void restablecer(RestablecerRequest datos) {
        String correo = normalizarCorreo(datos.correo());
        Usuario usuario = repositorio.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo"));

        Codigo guardado = codigos.get(correo);
        boolean valido = guardado != null
                && !reloj.instant().isAfter(guardado.expira())
                && guardado.valor().equals(datos.codigo().trim());
        if (!valido) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código es incorrecto o venció");
        }

        usuario.setClaveHash(Seguridad.sha256(datos.clave()));
        repositorio.save(usuario);
        codigos.remove(correo);
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }

    private record Codigo(String valor, Instant expira) {
    }
}