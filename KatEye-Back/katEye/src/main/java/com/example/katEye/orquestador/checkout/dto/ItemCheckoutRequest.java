package com.example.katEye.orquestador.checkout.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Producto y cantidad incluidos en el checkout")
public record ItemCheckoutRequest(
        @NotNull Long productoId,
        @NotNull @Min(1) @Max(10) Integer cantidad) {
}
