package com.example.katEye.modulos.catalogo.oferta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Oferta con precios y rango de vigencia")
public record OfertaResponse(
        Long id,
        Long productoId,
        String productoNombre,
        BigDecimal precioAnterior,
        BigDecimal precioOferta,
        Instant desde,
        Instant hasta,
        boolean vigente) {
}
