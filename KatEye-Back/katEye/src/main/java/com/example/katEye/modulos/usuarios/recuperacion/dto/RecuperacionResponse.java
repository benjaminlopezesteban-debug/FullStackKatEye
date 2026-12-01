package com.example.katEye.modulos.usuarios.recuperacion.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de la solicitud de recuperación")
public record RecuperacionResponse(String mensaje, String token) {
}
