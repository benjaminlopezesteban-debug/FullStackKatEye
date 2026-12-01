package com.example.katEye.modulos.usuarios.recuperacion.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Solicitud de recuperación de contraseña")
public record RecuperacionRequest(@NotBlank @Email String correo) {
}
