package com.example.katEye.modulos.usuarios.usuario.repository;

import com.example.katEye.modulos.usuarios.usuario.entity.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    List<Usuario> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "rol")
    @Query("SELECT u FROM Usuario u WHERE u.id = :id")
    Optional<Usuario> findByIdConRol(@Param("id") Long id);

    @Query("SELECT COUNT(u) FROM Usuario u JOIN u.rol r "
            + "WHERE LOWER(r.nombre) = LOWER(:rol) AND u.activo = true")
    long contarActivosPorRol(@Param("rol") String rol);
}
