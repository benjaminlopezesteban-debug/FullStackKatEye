package com.example.katEye.modulos.facturacion.detalleboleta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Línea de detalle de una boleta")
public record DetalleBoletaResponse(
        Long pedidoProductoId,
        String descripcion,
        int cantidad,
        BigDecimal precioUnitario) {
}
