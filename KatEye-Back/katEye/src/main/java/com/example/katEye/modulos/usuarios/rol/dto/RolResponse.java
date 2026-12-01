package com.example.katEye.modulos.usuarios.rol.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Rol del sistema")
public record RolResponse(Long id, String nombre) {
}
