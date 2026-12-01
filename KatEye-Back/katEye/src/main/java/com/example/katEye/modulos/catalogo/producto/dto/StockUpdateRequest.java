package com.example.katEye.modulos.catalogo.producto.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Ajuste de stock con motivo opcional")
public record StockUpdateRequest(
        @NotNull @Min(0) Integer stock,
        @Size(max = 200) String motivo) {
}
