package com.example.katEye.modulos.usuarios.recuperacion.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resultado de la validación de un token de recuperación")
public record TokenValidacionResponse(boolean valido, String correo) {
}
