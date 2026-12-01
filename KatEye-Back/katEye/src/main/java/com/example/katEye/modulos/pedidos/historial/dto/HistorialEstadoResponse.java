package com.example.katEye.modulos.pedidos.historial.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Cambio de estado registrado en el historial")
public record HistorialEstadoResponse(
        String estadoAnterior,
        String estadoNuevo,
        Long actorUsuarioId,
        String motivo,
        Instant fecha) {
}
