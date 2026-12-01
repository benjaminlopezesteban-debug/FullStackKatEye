package com.example.katEye.modulos.ubicacion.comuna.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Comuna perteneciente a una región")
public record ComunaResponse(String codigo, String nombre, String regionCodigo, String regionNombre) {
}
