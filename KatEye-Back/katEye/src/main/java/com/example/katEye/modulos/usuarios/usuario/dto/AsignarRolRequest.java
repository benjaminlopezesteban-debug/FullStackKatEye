package com.example.katEye.modulos.usuarios.usuario.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

@Schema(description = "Rol a asignar a un usuario")
public record AsignarRolRequest(@NotNull Long rolId) {
}
