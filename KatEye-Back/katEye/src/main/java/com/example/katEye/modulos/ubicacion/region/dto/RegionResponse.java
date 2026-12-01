package com.example.katEye.modulos.ubicacion.region.dto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Región del país")
public record RegionResponse(String codigo, String nombre) {
}
