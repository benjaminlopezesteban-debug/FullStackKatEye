package com.example.katEye.modulos.contenido.entradablog.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Entrada del blog con su contenido y estado de publicación")
public record EntradaBlogResponse(
        Long id,
        String slug,
        String titulo,
        String resumen,
        String imagen,
        List<BloqueBlog> contenido,
        boolean publicada,
        Instant publicadaEn,
        Long autorUsuarioId) {
}
