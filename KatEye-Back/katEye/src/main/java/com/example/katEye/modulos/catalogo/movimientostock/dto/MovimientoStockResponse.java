package com.example.katEye.modulos.catalogo.movimientostock.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Movimiento de stock registrado")
public record MovimientoStockResponse(
        Long id,
        Long productoId,
        String productoNombre,
        String tipo,
        Integer cantidad,
        String motivo,
        Long pedidoId,
        Long usuarioId) {
}
