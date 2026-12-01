package com.example.katEye.modulos.pedidos.pedido.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Nuevo estado de un pedido")
public record CambiarEstadoRequest(
        @NotBlank String estado,
        @Size(max = 300) String motivo) {
}
