package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nueva cantidad de un ítem del carrito")
public record ActualizarCantidadRequest(@NotNull @Min(1) @Max(10) Integer cantidad) {
}
