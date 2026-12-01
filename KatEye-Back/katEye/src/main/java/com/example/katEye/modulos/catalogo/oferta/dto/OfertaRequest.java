package com.example.katEye.modulos.catalogo.oferta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Datos para crear o actualizar una oferta con vigencia")
public record OfertaRequest(
        @NotNull Long productoId,
        @NotNull @DecimalMin("0") BigDecimal precioAnterior,
        @NotNull @DecimalMin("0") BigDecimal precioOferta,
        @NotNull Instant desde,
        @NotNull Instant hasta) {
}
