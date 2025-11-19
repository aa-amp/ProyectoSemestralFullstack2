package com.proyectosemestral.backend.repositorio;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.proyectosemestral.backend.model.Usuarios;

public interface UsuariosRepositorio extends JpaRepository<Usuarios, Long> {
    Optional<Usuarios> findByCorreo(String correo);
}