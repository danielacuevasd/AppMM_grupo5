package com.example.msusuarios.repository;

import com.example.msusuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import com.example.msusuarios.model.Rol;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    List<Usuario> findByRol(Rol rol);

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);
}