package com.example.katEye.modulos.catalogo.productoimagen.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Imagen asociada a un producto")
public record ProductoImagenResponse(Long id, Long productoId, String url, Short orden) {
}
