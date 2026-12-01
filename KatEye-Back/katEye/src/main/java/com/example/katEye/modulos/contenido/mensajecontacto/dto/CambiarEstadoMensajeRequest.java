package com.example.katEye.modulos.contenido.mensajecontacto.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Nuevo estado de un mensaje de contacto")
public record CambiarEstadoMensajeRequest(
        @NotBlank
        @Pattern(regexp = "LEIDO|RESPONDIDO", message = "debe ser LEIDO o RESPONDIDO")
        String estado) {
}
