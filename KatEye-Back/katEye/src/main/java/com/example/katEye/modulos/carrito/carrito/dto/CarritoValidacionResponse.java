package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Resultado de la validación de un carrito")
public record CarritoValidacionResponse(
        List<CarritoItemResponse> items,
        BigDecimal subtotal,
        BigDecimal ahorro,
        BigDecimal total) {
}
