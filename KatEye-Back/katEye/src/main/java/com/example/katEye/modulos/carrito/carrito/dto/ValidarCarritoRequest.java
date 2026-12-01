package com.example.katEye.modulos.carrito.carrito.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "Ítems a validar en el carrito")
public record ValidarCarritoRequest(@NotEmpty List<@Valid ItemCarritoRequest> items) {
}
