package com.example.katEye.modulos.pagos.pago.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Resultado de la transacción de pago")
public record PagoResponse(
        Long id,
        Long pedidoId,
        String numeroPedido,
        BigDecimal monto,
        String estado,
        java.time.Instant fecha,
        String codigoRespuesta,
        String motivo,
        String referenciaExterna) {
}
