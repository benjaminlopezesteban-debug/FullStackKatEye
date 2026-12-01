package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Carrito con sus ítems y totales")
public record CarritoResponse(
        Long id,
        Long usuarioId,
        List<CarritoItemResponse> items,
        BigDecimal subtotal,
        BigDecimal ahorro,
        BigDecimal total) {
}
