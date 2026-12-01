package com.example.katEye.modulos.facturacion.venta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Venta registrada")
public record VentaResponse(
        Long id,
        Long pedidoId,
        String numeroPedido,
        Instant fecha,
        BigDecimal montoNeto,
        BigDecimal montoIva,
        BigDecimal total,
        String estado) {
}
