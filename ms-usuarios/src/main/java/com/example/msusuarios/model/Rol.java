package com.example.msusuarios.model;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public enum Rol {
    CLIENTE, CHEF, MARKETING, VENTAS;

    // Sin rol (null o vacío) se asume CLIENTE; un valor desconocido responde 400
    public static Rol desde(String texto) {
        if (texto == null || texto.isBlank()) {
            return CLIENTE;
        }
        try {
            return valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Rol no válido. Use CLIENTE, CHEF, MARKETING o VENTAS");
        }
    }
}