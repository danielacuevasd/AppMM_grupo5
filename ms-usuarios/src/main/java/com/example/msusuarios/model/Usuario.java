package com.example.msusuarios.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios", uniqueConstraints = @UniqueConstraint(columnNames = "correo"))
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String correo;

    @Column(nullable = false)
    private String telefono;

    @Column(name = "clave_hash", nullable = false)
    private String claveHash;

    // El valor por defecto en la columna evita que falle el arranque con una base H2 que ya tiene usuarios
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(20) default 'CLIENTE'")
    private Rol rol = Rol.CLIENTE;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, String telefono, String claveHash, Rol rol) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.claveHash = claveHash;
        this.rol = rol;
    }


    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}