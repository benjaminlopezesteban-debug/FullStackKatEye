package com.example.katEye.modulos.usuarios.intentoacceso.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Intento de acceso registrado")
public record IntentoAccesoResponse(
        Long id,
        Long usuarioId,
        String tipo,
        String correo,
        String ip,
        boolean exitoso,
        Instant fecha) {
}
