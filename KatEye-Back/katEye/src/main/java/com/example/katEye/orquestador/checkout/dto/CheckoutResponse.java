package com.example.katEye.orquestador.checkout.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Resultado del checkout con el pedido creado")
public record CheckoutResponse(
        Long pedidoId,
        String numero,
        BigDecimal total,
        String estado) {
}
