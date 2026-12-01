package com.example.katEye.modulos.catalogo.categoria.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Categoría del catálogo")
public record CategoriaResponse(Long id, String slug, String nombre, Short orden) {
}
