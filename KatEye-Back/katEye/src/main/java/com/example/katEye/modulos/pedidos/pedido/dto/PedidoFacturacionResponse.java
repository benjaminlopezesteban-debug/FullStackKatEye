package com.example.katEye.modulos.pedidos.pedido.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Datos de facturación de un pedido")
public record PedidoFacturacionResponse(
        Long id,
        String numero,
        Long usuarioId,
        String contactoCorreo,
        BigDecimal total,
        List<PedidoProductoResponse> items) {
}
