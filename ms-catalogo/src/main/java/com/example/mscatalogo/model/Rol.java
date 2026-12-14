package com.example.mscatalogo.model;

import java.util.Optional;

// Roles del sistema. Es una copia del enum de ms-usuarios: cada microservicio se mantiene
// independiente y solo comparten el valor de la cabecera X-Rol.
public enum Rol {
    CLIENTE(false, false, false),
    CHEF(true, true, false),
    MARKETING(true, true, true),
    VENTAS(false, false, false);

    private final boolean puedeCrear;
    private final boolean puedeEditar;
    private final boolean puedeEliminar;

    Rol(boolean puedeCrear, boolean puedeEditar, boolean puedeEliminar) {
        this.puedeCrear = puedeCrear;
        this.puedeEditar = puedeEditar;
        this.puedeEliminar = puedeEliminar;
    }

    public boolean puedeCrear() { return puedeCrear; }
    public boolean puedeEditar() { return puedeEditar; }
    public boolean puedeEliminar() { return puedeEliminar; }

    // Un valor ausente o desconocido no es un rol válido
    public static Optional<Rol> desde(String texto) {
        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(valueOf(texto.trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}