package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Ítem del carrito")
public record CarritoItemResponse(
        Long productoId,
        String nombre,
        BigDecimal precioLista,
        BigDecimal precioUnitario,
        int cantidad,
        BigDecimal subtotal,
        BigDecimal ahorro,
        int stock,
        boolean disponible) {
}
