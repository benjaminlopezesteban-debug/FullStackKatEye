package com.example.katEye.modulos.pagos.pago.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Schema(description = "Datos para simular un pago")
public record PagoRequest(
        @NotNull Long pedidoId,
        @NotBlank
        @Pattern(regexp = "TARJETA|TRANSFERENCIA", message = "debe ser TARJETA o TRANSFERENCIA")
        String metodo) {
}
