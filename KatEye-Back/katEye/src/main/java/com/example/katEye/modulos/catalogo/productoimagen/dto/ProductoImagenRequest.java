package com.example.katEye.modulos.catalogo.productoimagen.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para asociar una imagen a un producto")
public record ProductoImagenRequest(
        @NotBlank @Size(max = 500) String url,
        @NotNull @Min(0) Short orden) {
}
