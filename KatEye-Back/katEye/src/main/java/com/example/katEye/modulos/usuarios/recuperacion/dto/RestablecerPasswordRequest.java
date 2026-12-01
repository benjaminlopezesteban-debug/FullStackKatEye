package com.example.katEye.modulos.usuarios.recuperacion.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para restablecer la contraseña")
public record RestablecerPasswordRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 4, max = 72) String password) {
}
