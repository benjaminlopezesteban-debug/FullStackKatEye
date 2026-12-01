package com.example.katEye.modulos.contenido.mensajecontacto.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Mensaje de contacto registrado")
public record MensajeContactoResponse(
        Long id,
        String nombre,
        String correo,
        String comentario,
        String estado,
        Long respondidoPor,
        Instant creadoEn) {
}
