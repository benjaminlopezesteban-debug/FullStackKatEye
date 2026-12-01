package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Producto y cantidad para agregar al carrito")
public record ItemCarritoRequest(
        @NotNull Long productoId,
        @NotNull @Min(1) @Max(10) Integer cantidad) {
}
