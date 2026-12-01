package com.example.katEye.modulos.catalogo.producto.dto;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Producto con precio de oferta, precio final e imagen")
public record ProductoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        BigDecimal precioOferta,
        BigDecimal precioFinal,
        Integer stock,
        Integer stockCritico,
        Long categoriaId,
        String categoriaNombre,
        String imagenUrl,
        boolean activo) {
}
