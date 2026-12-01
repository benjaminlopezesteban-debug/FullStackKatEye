package com.example.katEye.modulos.contenido.entradablog.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

@Schema(description = "Cambio de estado de publicación de una entrada")
public record PublicacionRequest(
        @NotNull Boolean publicada) {
}
