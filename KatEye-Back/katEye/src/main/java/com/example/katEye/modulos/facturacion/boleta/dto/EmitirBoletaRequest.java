package com.example.katEye.modulos.facturacion.boleta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

@Schema(description = "Datos para emitir una boleta")
public record EmitirBoletaRequest(
        @NotNull Long pedidoId,
        String rutReceptor) {
}
