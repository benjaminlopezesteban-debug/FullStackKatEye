package com.example.katEye.modulos.usuarios.usuario.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Usuario registrado")
public record UsuarioResponse(
        Long id,
        String nombre,
        String correo,
        String telefono,
        String regionCodigo,
        String regionNombre,
        String comunaCodigo,
        String comunaNombre,
        String rol,
        boolean activo) {
}
