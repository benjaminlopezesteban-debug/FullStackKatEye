package com.example.katEye.modulos.facturacion.boleta.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import com.example.katEye.modulos.facturacion.detalleboleta.dto.DetalleBoletaResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Schema(description = "Boleta emitida")
public record BoletaResponse(
        Long id,
        String folio,
        String tipoDocumento,
        String rutReceptor,
        Instant fechaEmision,
        BigDecimal montoNeto,
        BigDecimal montoIva,
        BigDecimal total,
        String estado,
        Long ventaId,
        Long pedidoId,
        String numeroPedido,
        List<DetalleBoletaResponse> detalles) {
}
