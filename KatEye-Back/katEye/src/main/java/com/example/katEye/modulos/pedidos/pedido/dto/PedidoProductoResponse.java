package com.example.katEye.modulos.pedidos.pedido.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Línea de producto de un pedido")
public record PedidoProductoResponse(
        Long id,
        Long productoId,
        String nombreSnapshot,
        BigDecimal precioUnitario,
        int cantidad,
        BigDecimal subtotal) {
}
