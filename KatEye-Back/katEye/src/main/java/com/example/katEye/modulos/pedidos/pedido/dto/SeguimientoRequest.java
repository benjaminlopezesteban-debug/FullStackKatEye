package com.example.katEye.modulos.pedidos.pedido.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Transportista y código de seguimiento")
public record SeguimientoRequest(
        @NotBlank @Size(max = 100) String transportista,
        @NotBlank @Size(max = 60) String codigoSeguimiento) {
}
